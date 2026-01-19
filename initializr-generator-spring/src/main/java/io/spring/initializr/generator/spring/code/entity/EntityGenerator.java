/*
 * Copyright 2012-2024 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.spring.initializr.generator.spring.code.entity;

import io.spring.initializr.generator.language.Annotation;
import io.spring.initializr.generator.language.Parameter;
import io.spring.initializr.generator.language.java.JavaCompilationUnit;
import io.spring.initializr.generator.language.java.JavaExpressionStatement;
import io.spring.initializr.generator.language.java.JavaFieldDeclaration;
import io.spring.initializr.generator.language.java.JavaMethodDeclaration;
import io.spring.initializr.generator.language.java.JavaReturnStatement;
import io.spring.initializr.generator.language.java.JavaSourceCode;
import io.spring.initializr.generator.language.java.JavaTypeDeclaration;
import io.spring.initializr.generator.spring.code.schema.EntityDefinition;
import io.spring.initializr.generator.spring.code.schema.FieldDefinition;

/**
 * Generates JPA entity classes from entity definitions.
 *
 * @author Spring Initializr Contributors
 */
public class EntityGenerator {

	private final String packageName;

	public EntityGenerator(String packageName) {
		this.packageName = packageName;
	}

	public JavaSourceCode generateEntity(EntityDefinition entity) {
		JavaSourceCode sourceCode = new JavaSourceCode();
		String entityPackage = this.packageName + ".entity";
		JavaCompilationUnit compilationUnit = sourceCode.createCompilationUnit(entityPackage, entity.getName());

		JavaTypeDeclaration entityClass = compilationUnit.createTypeDeclaration(entity.getName());
		entityClass.annotate(Annotation.name("javax.persistence.Entity"));

		if (entity.getTableName() != null && !entity.getTableName().isEmpty()) {
			entityClass.annotate(Annotation.name("javax.persistence.Table", (builder) -> builder
					.attribute("name", String.class, "\"" + entity.getTableName() + "\"")));
		}

		for (FieldDefinition field : entity.getFields()) {
			generateField(entityClass, field);
			generateGetter(entityClass, field);
			generateSetter(entityClass, field);
		}

		return sourceCode;
	}

	private void generateField(JavaTypeDeclaration typeDeclaration, FieldDefinition field) {
		String javaType = mapDataType(field.getType());
		JavaFieldDeclaration fieldDeclaration = JavaFieldDeclaration.field(field.getName()).modifiers(2)
				.returning(javaType);

		if (field.isPrimaryKey()) {
			fieldDeclaration.annotate(Annotation.name("javax.persistence.Id"));
			fieldDeclaration.annotate(Annotation.name("javax.persistence.GeneratedValue",
					(builder) -> builder.attribute("strategy", "javax.persistence.GenerationType", "IDENTITY")));
		}

		if (field.getColumnName() != null && !field.getColumnName().isEmpty()) {
			fieldDeclaration.annotate(Annotation.name("javax.persistence.Column", (builder) -> {
				builder.attribute("name", String.class, "\"" + field.getColumnName() + "\"");
				if (!field.isNullable()) {
					builder.attribute("nullable", boolean.class, "false");
				}
				if (field.isUnique()) {
					builder.attribute("unique", boolean.class, "true");
				}
				if (field.getLength() != null) {
					builder.attribute("length", int.class, field.getLength().toString());
				}
			}));
		}
		else if (!field.isNullable() || field.isUnique() || field.getLength() != null) {
			fieldDeclaration.annotate(Annotation.name("javax.persistence.Column", (builder) -> {
				if (!field.isNullable()) {
					builder.attribute("nullable", boolean.class, "false");
				}
				if (field.isUnique()) {
					builder.attribute("unique", boolean.class, "true");
				}
				if (field.getLength() != null) {
					builder.attribute("length", int.class, field.getLength().toString());
				}
			}));
		}

		typeDeclaration.addFieldDeclaration(fieldDeclaration);
	}

	private void generateGetter(JavaTypeDeclaration typeDeclaration, FieldDefinition field) {
		String javaType = mapDataType(field.getType());
		String methodName = "get" + capitalize(field.getName());
		JavaMethodDeclaration getter = JavaMethodDeclaration.method(methodName).modifiers(1).returning(javaType)
				.body(new JavaReturnStatement("this." + field.getName()));
		typeDeclaration.addMethodDeclaration(getter);
	}

	private void generateSetter(JavaTypeDeclaration typeDeclaration, FieldDefinition field) {
		String javaType = mapDataType(field.getType());
		String methodName = "set" + capitalize(field.getName());
		JavaMethodDeclaration setter = JavaMethodDeclaration.method(methodName).modifiers(1).returning("void")
				.parameters(new Parameter(javaType, field.getName()))
				.body(new JavaExpressionStatement("this." + field.getName() + " = " + field.getName()));
		typeDeclaration.addMethodDeclaration(setter);
	}

	private String mapDataType(String type) {
		switch (type.toLowerCase()) {
			case "string":
				return "String";
			case "integer":
			case "int":
				return "Integer";
			case "long":
				return "Long";
			case "double":
				return "Double";
			case "float":
				return "Float";
			case "boolean":
				return "Boolean";
			case "date":
				return "java.util.Date";
			case "localdate":
				return "java.time.LocalDate";
			case "localdatetime":
				return "java.time.LocalDateTime";
			case "bigdecimal":
				return "java.math.BigDecimal";
			default:
				return "String";
		}
	}

	private String capitalize(String str) {
		if (str == null || str.isEmpty()) {
			return str;
		}
		return str.substring(0, 1).toUpperCase() + str.substring(1);
	}

}
