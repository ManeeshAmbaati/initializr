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

package io.spring.initializr.generator.spring.code.service;

import io.spring.initializr.generator.language.Annotation;
import io.spring.initializr.generator.language.Parameter;
import io.spring.initializr.generator.language.java.JavaCompilationUnit;
import io.spring.initializr.generator.language.java.JavaExpressionStatement;
import io.spring.initializr.generator.language.java.JavaFieldDeclaration;
import io.spring.initializr.generator.language.java.JavaMethodDeclaration;
import io.spring.initializr.generator.language.java.JavaSourceCode;
import io.spring.initializr.generator.language.java.JavaTypeDeclaration;
import io.spring.initializr.generator.spring.code.schema.EntityDefinition;
import io.spring.initializr.generator.spring.code.schema.FieldDefinition;

/**
 * Generates service implementation with business logic.
 *
 * @author Spring Initializr Contributors
 */
public class ServiceImplGenerator {

	private final String packageName;

	public ServiceImplGenerator(String packageName) {
		this.packageName = packageName;
	}

	public JavaSourceCode generateServiceImpl(EntityDefinition entity) {
		JavaSourceCode sourceCode = new JavaSourceCode();
		String servicePackage = this.packageName + ".service.impl";
		String serviceImplClassName = entity.getName() + "ServiceImpl";
		JavaCompilationUnit compilationUnit = sourceCode.createCompilationUnit(servicePackage, serviceImplClassName);

		JavaTypeDeclaration serviceImplClass = compilationUnit.createTypeDeclaration(serviceImplClassName);
		serviceImplClass.annotate(Annotation.name("org.springframework.stereotype.Service"));

		String serviceInterface = this.packageName + ".service." + entity.getName() + "Service";
		serviceImplClass.implement(serviceInterface);

		String repositoryType = this.packageName + ".repository." + entity.getName() + "Repository";
		JavaFieldDeclaration repositoryField = JavaFieldDeclaration.field("repository").modifiers(2)
				.returning(repositoryType);
		repositoryField.annotate(Annotation.name("org.springframework.beans.factory.annotation.Autowired"));
		serviceImplClass.addFieldDeclaration(repositoryField);

		String dtoPackage = this.packageName + ".dto";
		String dtoType = dtoPackage + "." + entity.getName() + "Dto";
		String idType = findIdType(entity);

		generateCreateMethod(serviceImplClass, dtoType);
		generateUpdateMethod(serviceImplClass, dtoType, idType);
		generateGetByIdMethod(serviceImplClass, dtoType, idType);
		generateGetAllMethod(serviceImplClass, dtoType);
		generateDeleteMethod(serviceImplClass, idType);

		return sourceCode;
	}

	private void generateCreateMethod(JavaTypeDeclaration typeDeclaration, String dtoType) {
		JavaMethodDeclaration method = JavaMethodDeclaration.method("create").modifiers(1).returning(dtoType)
				.parameters(new Parameter(dtoType, "dto"));
		method.annotate(Annotation.name("Override"));
		method.body(new JavaExpressionStatement("// TODO: Implement create logic\nreturn null"));
		typeDeclaration.addMethodDeclaration(method);
	}

	private void generateUpdateMethod(JavaTypeDeclaration typeDeclaration, String dtoType, String idType) {
		JavaMethodDeclaration method = JavaMethodDeclaration.method("update").modifiers(1).returning(dtoType)
				.parameters(new Parameter(idType, "id"), new Parameter(dtoType, "dto"));
		method.annotate(Annotation.name("Override"));
		method.body(new JavaExpressionStatement("// TODO: Implement update logic\nreturn null"));
		typeDeclaration.addMethodDeclaration(method);
	}

	private void generateGetByIdMethod(JavaTypeDeclaration typeDeclaration, String dtoType, String idType) {
		JavaMethodDeclaration method = JavaMethodDeclaration.method("getById").modifiers(1).returning(dtoType)
				.parameters(new Parameter(idType, "id"));
		method.annotate(Annotation.name("Override"));
		method.body(new JavaExpressionStatement("// TODO: Implement getById logic\nreturn null"));
		typeDeclaration.addMethodDeclaration(method);
	}

	private void generateGetAllMethod(JavaTypeDeclaration typeDeclaration, String dtoType) {
		JavaMethodDeclaration method = JavaMethodDeclaration.method("getAll").modifiers(1)
				.returning("java.util.List<" + dtoType + ">");
		method.annotate(Annotation.name("Override"));
		method.body(new JavaExpressionStatement("// TODO: Implement getAll logic\nreturn null"));
		typeDeclaration.addMethodDeclaration(method);
	}

	private void generateDeleteMethod(JavaTypeDeclaration typeDeclaration, String idType) {
		JavaMethodDeclaration method = JavaMethodDeclaration.method("delete").modifiers(1).returning("void")
				.parameters(new Parameter(idType, "id"));
		method.annotate(Annotation.name("Override"));
		method.body(new JavaExpressionStatement("// TODO: Implement delete logic"));
		typeDeclaration.addMethodDeclaration(method);
	}

	private String findIdType(EntityDefinition entity) {
		for (FieldDefinition field : entity.getFields()) {
			if (field.isPrimaryKey()) {
				return mapDataType(field.getType());
			}
		}
		return "Long";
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

}
