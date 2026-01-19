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

import io.spring.initializr.generator.language.Parameter;
import io.spring.initializr.generator.language.java.JavaCompilationUnit;
import io.spring.initializr.generator.language.java.JavaMethodDeclaration;
import io.spring.initializr.generator.language.java.JavaSourceCode;
import io.spring.initializr.generator.language.java.JavaTypeDeclaration;
import io.spring.initializr.generator.spring.code.schema.EntityDefinition;
import io.spring.initializr.generator.spring.code.schema.FieldDefinition;

/**
 * Generates service interface for business logic layer.
 *
 * @author Spring Initializr Contributors
 */
public class ServiceGenerator {

	private final String packageName;

	public ServiceGenerator(String packageName) {
		this.packageName = packageName;
	}

	public JavaSourceCode generateServiceInterface(EntityDefinition entity) {
		JavaSourceCode sourceCode = new JavaSourceCode();
		String servicePackage = this.packageName + ".service";
		String serviceClassName = entity.getName() + "Service";
		JavaCompilationUnit compilationUnit = sourceCode.createCompilationUnit(servicePackage, serviceClassName);

		JavaTypeDeclaration serviceInterface = compilationUnit.createTypeDeclaration(serviceClassName);
		serviceInterface.modifiers(1537);

		String dtoPackage = this.packageName + ".dto";
		String dtoType = dtoPackage + "." + entity.getName() + "Dto";
		String idType = findIdType(entity);

		JavaMethodDeclaration createMethod = JavaMethodDeclaration.method("create").modifiers(1025).returning(dtoType)
				.parameters(new Parameter(dtoType, "dto"));
		serviceInterface.addMethodDeclaration(createMethod);

		JavaMethodDeclaration updateMethod = JavaMethodDeclaration.method("update").modifiers(1025).returning(dtoType)
				.parameters(new Parameter(idType, "id"), new Parameter(dtoType, "dto"));
		serviceInterface.addMethodDeclaration(updateMethod);

		JavaMethodDeclaration getByIdMethod = JavaMethodDeclaration.method("getById").modifiers(1025)
				.returning(dtoType).parameters(new Parameter(idType, "id"));
		serviceInterface.addMethodDeclaration(getByIdMethod);

		JavaMethodDeclaration getAllMethod = JavaMethodDeclaration.method("getAll").modifiers(1025)
				.returning("java.util.List<" + dtoType + ">");
		serviceInterface.addMethodDeclaration(getAllMethod);

		JavaMethodDeclaration deleteMethod = JavaMethodDeclaration.method("delete").modifiers(1025)
				.returning("void").parameters(new Parameter(idType, "id"));
		serviceInterface.addMethodDeclaration(deleteMethod);

		return sourceCode;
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
