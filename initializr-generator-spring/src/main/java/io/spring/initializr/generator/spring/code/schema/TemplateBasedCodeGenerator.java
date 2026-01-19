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

package io.spring.initializr.generator.spring.code.schema;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import io.spring.initializr.generator.io.template.MustacheTemplateRenderer;

/**
 * Simple template-based code generator for layered backend classes.
 *
 * @author Spring Initializr Contributors
 */
public class TemplateBasedCodeGenerator {

	private final MustacheTemplateRenderer templateRenderer;

	private final String packageName;

	public TemplateBasedCodeGenerator(MustacheTemplateRenderer templateRenderer, String packageName) {
		this.templateRenderer = templateRenderer;
		this.packageName = packageName;
	}

	public void generateEntity(EntityDefinition entity, Path sourceRoot) throws IOException {
		Map<String, Object> model = new HashMap<>();
		model.put("packageName", this.packageName);
		model.put("entityName", entity.getName());
		model.put("tableName", entity.getTableName());
		model.put("imports", getEntityImports(entity));
		model.put("fields", mapFields(entity.getFields(), false));

		String packagePath = this.packageName.replace('.', '/');
		Path entityDir = sourceRoot.resolve(packagePath + "/entity");
		Files.createDirectories(entityDir);
		Path entityFile = entityDir.resolve(entity.getName() + ".java");

		String content = this.templateRenderer.render("schema/entity", model);
		try (PrintWriter writer = new PrintWriter(Files.newOutputStream(entityFile))) {
			writer.print(content);
		}
	}

	public void generateDto(EntityDefinition entity, Path sourceRoot) throws IOException {
		Map<String, Object> model = new HashMap<>();
		model.put("packageName", this.packageName);
		model.put("entityName", entity.getName());
		model.put("imports", getDtoImports(entity));
		model.put("fields", mapFields(entity.getFields(), true));

		String packagePath = this.packageName.replace('.', '/');
		Path dtoDir = sourceRoot.resolve(packagePath + "/dto");
		Files.createDirectories(dtoDir);
		Path dtoFile = dtoDir.resolve(entity.getName() + "Dto.java");

		String content = this.templateRenderer.render("schema/dto", model);
		try (PrintWriter writer = new PrintWriter(Files.newOutputStream(dtoFile))) {
			writer.print(content);
		}
	}

	public void generateRepository(EntityDefinition entity, Path sourceRoot) throws IOException {
		Map<String, Object> model = new HashMap<>();
		model.put("packageName", this.packageName);
		model.put("entityName", entity.getName());
		model.put("idType", findIdType(entity));

		String packagePath = this.packageName.replace('.', '/');
		Path repoDir = sourceRoot.resolve(packagePath + "/repository");
		Files.createDirectories(repoDir);
		Path repoFile = repoDir.resolve(entity.getName() + "Repository.java");

		String content = this.templateRenderer.render("schema/repository", model);
		try (PrintWriter writer = new PrintWriter(Files.newOutputStream(repoFile))) {
			writer.print(content);
		}
	}

	public void generateService(EntityDefinition entity, Path sourceRoot) throws IOException {
		Map<String, Object> model = new HashMap<>();
		model.put("packageName", this.packageName);
		model.put("entityName", entity.getName());
		model.put("idType", findIdType(entity));

		String packagePath = this.packageName.replace('.', '/');
		Path serviceDir = sourceRoot.resolve(packagePath + "/service");
		Files.createDirectories(serviceDir);
		Path serviceFile = serviceDir.resolve(entity.getName() + "Service.java");

		String content = this.templateRenderer.render("schema/service", model);
		try (PrintWriter writer = new PrintWriter(Files.newOutputStream(serviceFile))) {
			writer.print(content);
		}
	}

	public void generateServiceImpl(EntityDefinition entity, Path sourceRoot) throws IOException {
		Map<String, Object> model = new HashMap<>();
		model.put("packageName", this.packageName);
		model.put("entityName", entity.getName());
		model.put("idType", findIdType(entity));

		String packagePath = this.packageName.replace('.', '/');
		Path serviceImplDir = sourceRoot.resolve(packagePath + "/service/impl");
		Files.createDirectories(serviceImplDir);
		Path serviceImplFile = serviceImplDir.resolve(entity.getName() + "ServiceImpl.java");

		String content = this.templateRenderer.render("schema/service-impl", model);
		try (PrintWriter writer = new PrintWriter(Files.newOutputStream(serviceImplFile))) {
			writer.print(content);
		}
	}

	public void generateController(EntityDefinition entity, Path sourceRoot) throws IOException {
		Map<String, Object> model = new HashMap<>();
		model.put("packageName", this.packageName);
		model.put("entityName", entity.getName());
		model.put("entityPath", entity.getName().toLowerCase() + "s");
		model.put("idType", findIdType(entity));

		String packagePath = this.packageName.replace('.', '/');
		Path controllerDir = sourceRoot.resolve(packagePath + "/controller");
		Files.createDirectories(controllerDir);
		Path controllerFile = controllerDir.resolve(entity.getName() + "Controller.java");

		String content = this.templateRenderer.render("schema/controller", model);
		try (PrintWriter writer = new PrintWriter(Files.newOutputStream(controllerFile))) {
			writer.print(content);
		}
	}

	private List<Map<String, Object>> mapFields(List<FieldDefinition> fields, boolean excludePrimaryKey) {
		return fields.stream().filter((field) -> !excludePrimaryKey || !field.isPrimaryKey()).map((field) -> {
			Map<String, Object> fieldMap = new HashMap<>();
			fieldMap.put("fieldName", field.getName());
			fieldMap.put("capitalizedFieldName", capitalize(field.getName()));
			fieldMap.put("javaType", mapDataType(field.getType()));
			fieldMap.put("primaryKey", field.isPrimaryKey());
			fieldMap.put("nullable", field.isNullable());
			fieldMap.put("notNullable", !field.isNullable());
			fieldMap.put("unique", field.isUnique());
			fieldMap.put("length", field.getLength());
			fieldMap.put("columnName", field.getColumnName());
			fieldMap.put("isString", "String".equals(mapDataType(field.getType())));

			boolean hasColumnAnnotation = field.getColumnName() != null || !field.isNullable() || field.isUnique()
					|| field.getLength() != null;
			fieldMap.put("hasColumnAnnotation", hasColumnAnnotation);
			fieldMap.put("hasSize", field.getLength() != null && "String".equals(mapDataType(field.getType())));

			return fieldMap;
		}).collect(java.util.stream.Collectors.toList());
	}

	private Set<String> getEntityImports(EntityDefinition entity) {
		Set<String> imports = new HashSet<>();
		imports.add("javax.persistence.Entity");
		if (entity.getTableName() != null) {
			imports.add("javax.persistence.Table");
		}
		boolean hasPrimaryKey = entity.getFields().stream().anyMatch(FieldDefinition::isPrimaryKey);
		if (hasPrimaryKey) {
			imports.add("javax.persistence.Id");
			imports.add("javax.persistence.GeneratedValue");
			imports.add("javax.persistence.GenerationType");
		}
		boolean hasColumn = entity.getFields().stream()
				.anyMatch((f) -> f.getColumnName() != null || !f.isNullable() || f.isUnique() || f.getLength() != null);
		if (hasColumn) {
			imports.add("javax.persistence.Column");
		}
		return imports;
	}

	private Set<String> getDtoImports(EntityDefinition entity) {
		Set<String> imports = new HashSet<>();
		boolean hasNotNull = entity.getFields().stream().anyMatch((f) -> !f.isNullable() && !f.isPrimaryKey());
		if (hasNotNull) {
			imports.add("javax.validation.constraints.NotNull");
			imports.add("javax.validation.constraints.NotBlank");
		}
		boolean hasSize = entity.getFields().stream()
				.anyMatch((f) -> f.getLength() != null && "String".equals(mapDataType(f.getType())));
		if (hasSize) {
			imports.add("javax.validation.constraints.Size");
		}
		return imports;
	}

	private String findIdType(EntityDefinition entity) {
		return entity.getFields().stream().filter(FieldDefinition::isPrimaryKey).findFirst()
				.map((field) -> mapDataType(field.getType())).orElse("Long");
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
