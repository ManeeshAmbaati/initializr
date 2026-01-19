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

package io.spring.initializr.generator.spring.code.repository;

import io.spring.initializr.generator.language.Annotation;
import io.spring.initializr.generator.language.java.JavaCompilationUnit;
import io.spring.initializr.generator.language.java.JavaSourceCode;
import io.spring.initializr.generator.language.java.JavaTypeDeclaration;
import io.spring.initializr.generator.spring.code.schema.EntityDefinition;
import io.spring.initializr.generator.spring.code.schema.FieldDefinition;

/**
 * Generates Spring Data JPA repository interfaces.
 *
 * @author Spring Initializr Contributors
 */
public class RepositoryGenerator {

	private final String packageName;

	public RepositoryGenerator(String packageName) {
		this.packageName = packageName;
	}

	public JavaSourceCode generateRepository(EntityDefinition entity) {
		JavaSourceCode sourceCode = new JavaSourceCode();
		String repositoryPackage = this.packageName + ".repository";
		String repositoryClassName = entity.getName() + "Repository";
		JavaCompilationUnit compilationUnit = sourceCode.createCompilationUnit(repositoryPackage, repositoryClassName);

		JavaTypeDeclaration repositoryInterface = compilationUnit.createTypeDeclaration(repositoryClassName);
		repositoryInterface.modifiers(1537);

		String idType = findIdType(entity);
		String entityPackage = this.packageName + ".entity";
		repositoryInterface
				.extend("org.springframework.data.jpa.repository.JpaRepository<" + entityPackage + "." + entity.getName() + ", " + idType + ">");

		repositoryInterface.annotate(Annotation.name("org.springframework.stereotype.Repository"));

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
