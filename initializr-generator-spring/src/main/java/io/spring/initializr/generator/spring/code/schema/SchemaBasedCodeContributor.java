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
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import io.spring.initializr.generator.io.IndentingWriterFactory;
import io.spring.initializr.generator.language.SourceCodeWriter;
import io.spring.initializr.generator.language.java.JavaSourceCode;
import io.spring.initializr.generator.project.ProjectDescription;
import io.spring.initializr.generator.project.contributor.ProjectContributor;
import io.spring.initializr.generator.spring.code.controller.ControllerGenerator;
import io.spring.initializr.generator.spring.code.dto.DtoGenerator;
import io.spring.initializr.generator.spring.code.entity.EntityGenerator;
import io.spring.initializr.generator.spring.code.repository.RepositoryGenerator;
import io.spring.initializr.generator.spring.code.service.ServiceGenerator;
import io.spring.initializr.generator.spring.code.service.ServiceImplGenerator;

/**
 * {@link ProjectContributor} that generates layered backend code from a schema file.
 *
 * @author Spring Initializr Contributors
 */
public class SchemaBasedCodeContributor implements ProjectContributor {

	private final ProjectDescription projectDescription;

	private final SourceCodeWriter<JavaSourceCode> sourceWriter;

	private final IndentingWriterFactory indentingWriterFactory;

	private final Path schemaFile;

	public SchemaBasedCodeContributor(ProjectDescription projectDescription,
			SourceCodeWriter<JavaSourceCode> sourceWriter, IndentingWriterFactory indentingWriterFactory,
			Path schemaFile) {
		this.projectDescription = projectDescription;
		this.sourceWriter = sourceWriter;
		this.indentingWriterFactory = indentingWriterFactory;
		this.schemaFile = schemaFile;
	}

	@Override
	public void contribute(Path projectRoot) throws IOException {
		if (this.schemaFile == null || !Files.exists(this.schemaFile)) {
			return;
		}

		String packageName = this.projectDescription.getPackageName();
		SchemaParser parser = new SchemaParser();

		try (InputStream is = Files.newInputStream(this.schemaFile)) {
			List<EntityDefinition> entities = parser.parseExcel(is);

			for (EntityDefinition entity : entities) {
				generateLayersForEntity(projectRoot, packageName, entity);
			}
		}
	}

	private void generateLayersForEntity(Path projectRoot, String packageName, EntityDefinition entity)
			throws IOException {
		Path sourceRoot = projectRoot.resolve("src/main/java");

		EntityGenerator entityGenerator = new EntityGenerator(packageName);
		JavaSourceCode entityCode = entityGenerator.generateEntity(entity);
		this.sourceWriter.writeTo(sourceRoot, entityCode);

		DtoGenerator dtoGenerator = new DtoGenerator(packageName);
		JavaSourceCode dtoCode = dtoGenerator.generateDto(entity);
		this.sourceWriter.writeTo(sourceRoot, dtoCode);

		RepositoryGenerator repositoryGenerator = new RepositoryGenerator(packageName);
		JavaSourceCode repositoryCode = repositoryGenerator.generateRepository(entity);
		this.sourceWriter.writeTo(sourceRoot, repositoryCode);

		ServiceGenerator serviceGenerator = new ServiceGenerator(packageName);
		JavaSourceCode serviceCode = serviceGenerator.generateServiceInterface(entity);
		this.sourceWriter.writeTo(sourceRoot, serviceCode);

		ServiceImplGenerator serviceImplGenerator = new ServiceImplGenerator(packageName);
		JavaSourceCode serviceImplCode = serviceImplGenerator.generateServiceImpl(entity);
		this.sourceWriter.writeTo(sourceRoot, serviceImplCode);

		ControllerGenerator controllerGenerator = new ControllerGenerator(packageName);
		JavaSourceCode controllerCode = controllerGenerator.generateController(entity);
		this.sourceWriter.writeTo(sourceRoot, controllerCode);
	}

}
