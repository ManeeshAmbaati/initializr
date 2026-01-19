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

package io.spring.initializr.generator.spring.code.controller;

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
 * Generates REST controller with CRUD endpoints.
 *
 * @author Spring Initializr Contributors
 */
public class ControllerGenerator {

	private final String packageName;

	public ControllerGenerator(String packageName) {
		this.packageName = packageName;
	}

	public JavaSourceCode generateController(EntityDefinition entity) {
		JavaSourceCode sourceCode = new JavaSourceCode();
		String controllerPackage = this.packageName + ".controller";
		String controllerClassName = entity.getName() + "Controller";
		JavaCompilationUnit compilationUnit = sourceCode.createCompilationUnit(controllerPackage, controllerClassName);

		JavaTypeDeclaration controllerClass = compilationUnit.createTypeDeclaration(controllerClassName);
		controllerClass.annotate(Annotation.name("org.springframework.web.bind.annotation.RestController"));
		controllerClass.annotate(Annotation.name("org.springframework.web.bind.annotation.RequestMapping",
				(builder) -> builder.attribute("value", String.class,
						"\"/api/" + entity.getName().toLowerCase() + "s\"")));

		String serviceType = this.packageName + ".service." + entity.getName() + "Service";
		JavaFieldDeclaration serviceField = JavaFieldDeclaration.field("service").modifiers(2).returning(serviceType);
		serviceField.annotate(Annotation.name("org.springframework.beans.factory.annotation.Autowired"));
		controllerClass.addFieldDeclaration(serviceField);

		String dtoPackage = this.packageName + ".dto";
		String dtoType = dtoPackage + "." + entity.getName() + "Dto";
		String idType = findIdType(entity);

		generateCreateEndpoint(controllerClass, dtoType);
		generateUpdateEndpoint(controllerClass, dtoType, idType);
		generateGetByIdEndpoint(controllerClass, dtoType, idType);
		generateGetAllEndpoint(controllerClass, dtoType);
		generateDeleteEndpoint(controllerClass, idType);

		return sourceCode;
	}

	private void generateCreateEndpoint(JavaTypeDeclaration typeDeclaration, String dtoType) {
		JavaMethodDeclaration method = JavaMethodDeclaration.method("create")
				.modifiers(1).returning("org.springframework.http.ResponseEntity<" + dtoType + ">")
				.parameters(new Parameter(dtoType, "dto"));
		method.annotate(Annotation.name("org.springframework.web.bind.annotation.PostMapping"));
		method.annotate(Annotation.name("javax.validation.Valid"));
		method.body(new JavaReturnStatement(
				"org.springframework.http.ResponseEntity.ok(service.create(dto))"));
		typeDeclaration.addMethodDeclaration(method);
	}

	private void generateUpdateEndpoint(JavaTypeDeclaration typeDeclaration, String dtoType, String idType) {
		JavaMethodDeclaration method = JavaMethodDeclaration.method("update")
				.modifiers(1).returning("org.springframework.http.ResponseEntity<" + dtoType + ">")
				.parameters(new Parameter(idType, "id"), new Parameter(dtoType, "dto"));
		method.annotate(Annotation.name("org.springframework.web.bind.annotation.PutMapping",
				(builder) -> builder.attribute("value", String.class, "\"/{id}\"")));
		method.annotate(Annotation.name("javax.validation.Valid"));
		method.body(new JavaReturnStatement(
				"org.springframework.http.ResponseEntity.ok(service.update(id, dto))"));
		typeDeclaration.addMethodDeclaration(method);
	}

	private void generateGetByIdEndpoint(JavaTypeDeclaration typeDeclaration, String dtoType, String idType) {
		JavaMethodDeclaration method = JavaMethodDeclaration.method("getById")
				.modifiers(1).returning("org.springframework.http.ResponseEntity<" + dtoType + ">")
				.parameters(new Parameter(idType, "id"));
		method.annotate(Annotation.name("org.springframework.web.bind.annotation.GetMapping",
				(builder) -> builder.attribute("value", String.class, "\"/{id}\"")));
		method.body(new JavaReturnStatement(
				"org.springframework.http.ResponseEntity.ok(service.getById(id))"));
		typeDeclaration.addMethodDeclaration(method);
	}

	private void generateGetAllEndpoint(JavaTypeDeclaration typeDeclaration, String dtoType) {
		JavaMethodDeclaration method = JavaMethodDeclaration.method("getAll")
				.modifiers(1).returning("org.springframework.http.ResponseEntity<java.util.List<" + dtoType + ">>")
				;
		method.annotate(Annotation.name("org.springframework.web.bind.annotation.GetMapping"));
		method.body(new JavaReturnStatement(
				"org.springframework.http.ResponseEntity.ok(service.getAll())"));
		typeDeclaration.addMethodDeclaration(method);
	}

	private void generateDeleteEndpoint(JavaTypeDeclaration typeDeclaration, String idType) {
		JavaMethodDeclaration method = JavaMethodDeclaration.method("delete")
				.modifiers(1).returning("org.springframework.http.ResponseEntity<Void>")
				.parameters(new Parameter(idType, "id"));
		method.annotate(Annotation.name("org.springframework.web.bind.annotation.DeleteMapping",
				(builder) -> builder.attribute("value", String.class, "\"/{id}\"")));
		method.body(new JavaExpressionStatement(
				"service.delete(id);\nreturn org.springframework.http.ResponseEntity.noContent().build()"));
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
