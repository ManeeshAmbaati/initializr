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

import io.spring.initializr.generator.io.template.MustacheTemplateRenderer;
import io.spring.initializr.generator.project.ProjectDescription;
import io.spring.initializr.generator.project.contributor.ProjectContributor;

/**
 * {@link ProjectContributor} that generates layered backend code from a schema file.
 *
 * @author Spring Initializr Contributors
 */
public class SchemaBasedCodeContributor implements ProjectContributor {

	private final ProjectDescription projectDescription;

	private final MustacheTemplateRenderer templateRenderer;

	private final Path schemaFile;

	public SchemaBasedCodeContributor(ProjectDescription projectDescription,
			MustacheTemplateRenderer templateRenderer, Path schemaFile) {
		this.projectDescription = projectDescription;
		this.templateRenderer = templateRenderer;
		this.schemaFile = schemaFile;
	}

	@Override
	public void contribute(Path projectRoot) throws IOException {
		if (this.schemaFile == null || !Files.exists(this.schemaFile)) {
			return;
		}

		String packageName = this.projectDescription.getPackageName();
		SchemaParser parser = new SchemaParser();
		TemplateBasedCodeGenerator generator = new TemplateBasedCodeGenerator(this.templateRenderer, packageName);

		try (InputStream is = Files.newInputStream(this.schemaFile)) {
			List<EntityDefinition> entities = parser.parseExcel(is);

			Path sourceRoot = projectRoot.resolve("src/main/java");

			for (EntityDefinition entity : entities) {
				generator.generateEntity(entity, sourceRoot);
				generator.generateDto(entity, sourceRoot);
				generator.generateRepository(entity, sourceRoot);
				generator.generateService(entity, sourceRoot);
				generator.generateServiceImpl(entity, sourceRoot);
				generator.generateController(entity, sourceRoot);
			}
		}
	}

}
