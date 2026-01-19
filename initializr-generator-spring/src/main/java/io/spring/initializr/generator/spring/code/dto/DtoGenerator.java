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

package io.spring.initializr.generator.spring.code.dto;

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
 * Generates DTO classes with validation from entity definitions.
 *
 * @author Spring Initializr Contributors
 */
public class DtoGenerator {

	private final String packageName;

	public DtoGenerator(String packageName) {
		this.packageName = packageName;
	}

	public JavaSourceCode generateDto(EntityDefinition entity) {
		JavaSourceCode sourceCode = new JavaSourceCode();
		String dtoPackage = this.packageName + ".dto";
		String dtoClassName = entity.getName() + "Dto";
		JavaCompilationUnit compilationUnit = sourceCode.createCompilationUnit(dtoPackage, dtoClassName);

		JavaTypeDeclaration dtoClass = compilationUnit.createTypeDeclaration(dtoClassName);

		for (FieldDefinition field : entity.getFields()) {
			if (!field.isPrimaryKey()) {
				generateField(dtoClass, field);
				generateGetter(dtoClass, field);
				generateSetter(dtoClass, field);
			}
		}

		return sourceCode;
	}

	private void generateField(JavaTypeDeclaration typeDeclaration, FieldDefinition field) {
		String javaType = mapDataType(field.getType());
		JavaFieldDeclaration fieldDeclaration = JavaFieldDeclaration.field(field.getName()).modifiers(2)
				.returning(javaType);

		if (!field.isNullable()) {
			fieldDeclaration.annotate(Annotation.name("javax.validation.constraints.NotNull"));
		}

		if ("String".equals(javaType) && !field.isNullable()) {
			fieldDeclaration.annotate(Annotation.name("javax.validation.constraints.NotBlank"));
		}

		if (field.getLength() != null && "String".equals(javaType)) {
			fieldDeclaration.annotate(Annotation.name("javax.validation.constraints.Size",
					(builder) -> builder.attribute("max", int.class, field.getLength().toString())));
		}

		for (String validation : field.getValidations()) {
			applyValidation(fieldDeclaration, validation);
		}

		typeDeclaration.addFieldDeclaration(fieldDeclaration);
	}

	private void applyValidation(JavaFieldDeclaration field, String validation) {
		String validationLower = validation.toLowerCase();
		if (validationLower.equals("email")) {
			field.annotate(Annotation.name("javax.validation.constraints.Email"));
		}
		else if (validationLower.startsWith("min:")) {
			String value = validation.substring(4);
			field.annotate(Annotation.name("javax.validation.constraints.Min",
					(builder) -> builder.attribute("value", long.class, value)));
		}
		else if (validationLower.startsWith("max:")) {
			String value = validation.substring(4);
			field.annotate(Annotation.name("javax.validation.constraints.Max",
					(builder) -> builder.attribute("value", long.class, value)));
		}
		else if (validationLower.startsWith("pattern:")) {
			String pattern = validation.substring(8);
			field.annotate(Annotation.name("javax.validation.constraints.Pattern",
					(builder) -> builder.attribute("regexp", String.class, "\"" + pattern + "\"")));
		}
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
