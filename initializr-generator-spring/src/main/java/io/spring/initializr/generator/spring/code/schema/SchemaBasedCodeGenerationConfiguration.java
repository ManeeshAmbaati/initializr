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

import java.nio.file.Path;

import io.spring.initializr.generator.condition.ConditionalOnPlatformVersion;
import io.spring.initializr.generator.io.IndentingWriterFactory;
import io.spring.initializr.generator.language.SourceCodeWriter;
import io.spring.initializr.generator.language.java.JavaSourceCode;
import io.spring.initializr.generator.project.ProjectDescription;
import io.spring.initializr.generator.project.ProjectGenerationConfiguration;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;

/**
 * Configuration for schema-based code generation.
 *
 * @author Spring Initializr Contributors
 */
@ProjectGenerationConfiguration
@ConditionalOnPlatformVersion("[2.0.0,3.0.0)")
public class SchemaBasedCodeGenerationConfiguration {

	@Bean
	public SchemaBasedCodeContributor schemaBasedCodeContributor(ProjectDescription projectDescription,
			SourceCodeWriter<JavaSourceCode> sourceWriter, IndentingWriterFactory indentingWriterFactory,
			ObjectProvider<Path> schemaFileProvider) {
		Path schemaFile = schemaFileProvider.getIfAvailable();
		return new SchemaBasedCodeContributor(projectDescription, sourceWriter, indentingWriterFactory, schemaFile);
	}

}
