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
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Parser for Excel-based schema definitions. Expects the following Excel format: Sheet name
 * = Entity name Header row: FieldName | DataType | Nullable | PrimaryKey | Unique | Length
 * | Validations Data rows: field definitions
 *
 * @author Spring Initializr Contributors
 */
public class SchemaParser {

	public List<EntityDefinition> parseExcel(InputStream inputStream) throws IOException {
		List<EntityDefinition> entities = new ArrayList<>();

		try (Workbook workbook = new XSSFWorkbook(inputStream)) {
			for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
				Sheet sheet = workbook.getSheetAt(i);
				EntityDefinition entity = parseSheet(sheet);
				if (entity != null && !entity.getFields().isEmpty()) {
					entities.add(entity);
				}
			}
		}

		return entities;
	}

	private EntityDefinition parseSheet(Sheet sheet) {
		String entityName = sheet.getSheetName();
		EntityDefinition entity = new EntityDefinition(entityName);

		int headerRowNum = findHeaderRow(sheet);
		if (headerRowNum < 0) {
			return null;
		}

		for (int rowNum = headerRowNum + 1; rowNum <= sheet.getLastRowNum(); rowNum++) {
			Row row = sheet.getRow(rowNum);
			if (row != null && !isRowEmpty(row)) {
				FieldDefinition field = parseFieldRow(row);
				if (field != null) {
					entity.addField(field);
				}
			}
		}

		return entity;
	}

	private int findHeaderRow(Sheet sheet) {
		for (int i = 0; i <= Math.min(5, sheet.getLastRowNum()); i++) {
			Row row = sheet.getRow(i);
			if (row != null) {
				Cell firstCell = row.getCell(0);
				if (firstCell != null && getCellValueAsString(firstCell).equalsIgnoreCase("FieldName")) {
					return i;
				}
			}
		}
		return -1;
	}

	private FieldDefinition parseFieldRow(Row row) {
		String fieldName = getCellValueAsString(row.getCell(0));
		String dataType = getCellValueAsString(row.getCell(1));

		if (fieldName.isEmpty() || dataType.isEmpty()) {
			return null;
		}

		FieldDefinition field = new FieldDefinition(fieldName, dataType);

		String nullable = getCellValueAsString(row.getCell(2));
		field.setNullable(!"false".equalsIgnoreCase(nullable) && !"no".equalsIgnoreCase(nullable)
				&& !"n".equalsIgnoreCase(nullable));

		String primaryKey = getCellValueAsString(row.getCell(3));
		field.setPrimaryKey("true".equalsIgnoreCase(primaryKey) || "yes".equalsIgnoreCase(primaryKey)
				|| "y".equalsIgnoreCase(primaryKey));

		String unique = getCellValueAsString(row.getCell(4));
		field.setUnique("true".equalsIgnoreCase(unique) || "yes".equalsIgnoreCase(unique)
				|| "y".equalsIgnoreCase(unique));

		String length = getCellValueAsString(row.getCell(5));
		if (!length.isEmpty()) {
			try {
				field.setLength(Integer.parseInt(length));
			}
			catch (NumberFormatException ex) {
			}
		}

		String validations = getCellValueAsString(row.getCell(6));
		if (!validations.isEmpty()) {
			for (String validation : validations.split(",")) {
				field.addValidation(validation.trim());
			}
		}

		return field;
	}

	private String getCellValueAsString(Cell cell) {
		if (cell == null) {
			return "";
		}
		switch (cell.getCellType()) {
			case STRING:
				return cell.getStringCellValue().trim();
			case NUMERIC:
				return String.valueOf((int) cell.getNumericCellValue());
			case BOOLEAN:
				return String.valueOf(cell.getBooleanCellValue());
			default:
				return "";
		}
	}

	private boolean isRowEmpty(Row row) {
		for (int cellNum = 0; cellNum < 7; cellNum++) {
			Cell cell = row.getCell(cellNum);
			if (cell != null && !getCellValueAsString(cell).isEmpty()) {
				return false;
			}
		}
		return true;
	}

}
