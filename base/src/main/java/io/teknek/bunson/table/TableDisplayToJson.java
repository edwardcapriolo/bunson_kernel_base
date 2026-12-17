/*
 *  Copyright 2018 TWO SIGMA OPEN SOURCE, LLC
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */

package io.teknek.bunson.table;

import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import io.teknek.bunson.chart.Color;
import io.teknek.bunson.chart.serializer.ColorSerializer;
import io.teknek.bunson.jvm.serialization.DateSerializer;
import io.teknek.bunson.table.format.DecimalStringFormat;
import io.teknek.bunson.table.format.HTMLStringFormat;
import io.teknek.bunson.table.format.ImageStringFormat;
import io.teknek.bunson.table.format.TableDisplayStringFormat;
import io.teknek.bunson.table.format.TimeStringFormat;
import io.teknek.bunson.table.format.ValueStringFormat;
import io.teknek.bunson.table.highlight.HeatmapHighlighter;
import io.teknek.bunson.table.highlight.TableDisplayCellHighlighter;
import io.teknek.bunson.table.highlight.ThreeColorHeatmapHighlighter;
import io.teknek.bunson.table.highlight.UniqueEntriesHighlighter;
import io.teknek.bunson.table.highlight.ValueHighlighter;
import io.teknek.bunson.table.renderer.DataBarsRenderer;
import io.teknek.bunson.table.renderer.TableDisplayCellRenderer;
import io.teknek.bunson.table.serializer.DataBarsRendererSerializer;
import io.teknek.bunson.table.serializer.DecimalStringFormatSerializer;
import io.teknek.bunson.table.serializer.HTMLStringFormatSerializer;
import io.teknek.bunson.table.serializer.HeatmapHighlighterSerializer;
import io.teknek.bunson.table.serializer.ImageStringFormatSerializer;
import io.teknek.bunson.table.serializer.TableDisplaySerializer;
import io.teknek.bunson.table.serializer.TableSettings;
import io.teknek.bunson.table.serializer.ThreeColorHeatmapHighlighterSerializer;
import io.teknek.bunson.table.serializer.TimeStringFormatSerializer;
import io.teknek.bunson.table.serializer.UniqueEntriesHighlighterSerializer;
import io.teknek.bunson.table.serializer.ValueHighlighterSerializer;
import io.teknek.bunson.table.serializer.ValueStringFormatSerializer;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.fasterxml.jackson.databind.SerializationFeature.WRITE_ENUMS_USING_TO_STRING;
import static io.teknek.bunson.table.serializer.ObservableTableDisplaySerializer.DOUBLE_CLICK_TAG;
import static io.teknek.bunson.table.serializer.ObservableTableDisplaySerializer.HAS_DOUBLE_CLICK_ACTION;
import static io.teknek.bunson.table.serializer.TableDisplaySerializer.ALIGNMENT_FOR_COLUMN;
import static io.teknek.bunson.table.serializer.TableDisplaySerializer.ALIGNMENT_FOR_TYPE;
import static io.teknek.bunson.table.serializer.TableDisplaySerializer.CELL_HIGHLIGHTERS;
import static io.teknek.bunson.table.serializer.TableDisplaySerializer.COLUMNS_FROZEN;
import static io.teknek.bunson.table.serializer.TableDisplaySerializer.COLUMNS_VISIBLE;
import static io.teknek.bunson.table.serializer.TableDisplaySerializer.COLUMN_ORDER;
import static io.teknek.bunson.table.serializer.TableDisplaySerializer.DATA_FONT_SIZE;
import static io.teknek.bunson.table.serializer.TableDisplaySerializer.FILTERED_VALUES;
import static io.teknek.bunson.table.serializer.TableDisplaySerializer.FONT_COLOR;
import static io.teknek.bunson.table.serializer.TableDisplaySerializer.HAS_INDEX;
import static io.teknek.bunson.table.serializer.TableDisplaySerializer.HEADERS_VERTICAL;
import static io.teknek.bunson.table.serializer.TableDisplaySerializer.HEADER_FONT_SIZE;
import static io.teknek.bunson.table.serializer.TableDisplaySerializer.RENDERER_FOR_COLUMN;
import static io.teknek.bunson.table.serializer.TableDisplaySerializer.RENDERER_FOR_TYPE;
import static io.teknek.bunson.table.serializer.TableDisplaySerializer.ROWS_TO_SHOW;
import static io.teknek.bunson.table.serializer.TableDisplaySerializer.STRING_FORMAT_FOR_COLUMN;
import static io.teknek.bunson.table.serializer.TableDisplaySerializer.STRING_FORMAT_FOR_TYPE;
import static io.teknek.bunson.table.serializer.TableDisplaySerializer.TIME_ZONE;
import static io.teknek.bunson.table.serializer.TableDisplaySerializer.TOOLTIPS;
import static io.teknek.bunson.table.serializer.TableDisplaySerializer.VALUES;

public class TableDisplayToJson {

  private ObjectMapper mapper;
  private TableSettings settings;

  public TableDisplayToJson() {
    this(new BxTableSettings());
  }

  public TableDisplayToJson(TableSettings settings) {
    this.settings = settings;
    SimpleModule module = tableDisplayModule();
    mapper = new ObjectMapper();
    mapper.enable(WRITE_ENUMS_USING_TO_STRING);
    mapper.registerModule(module);
  }

  public SimpleModule tableDisplayModule() {
    SimpleModule module = new SimpleModule("TableDisplaySerializer", new Version(1, 0, 0, null));
    module.addSerializer(TableDisplay.class, new TableDisplaySerializer(settings));
    module.addSerializer(ValueStringFormat.class, new ValueStringFormatSerializer());
    module.addSerializer(DecimalStringFormat.class, new DecimalStringFormatSerializer());
    module.addSerializer(HTMLStringFormat.class, new HTMLStringFormatSerializer());
    module.addSerializer(TimeStringFormat.class, new TimeStringFormatSerializer());
    module.addSerializer(ImageStringFormat.class, new ImageStringFormatSerializer());
    module.addSerializer(DataBarsRenderer.class, new DataBarsRendererSerializer());
    module.addSerializer(HeatmapHighlighter.class, new HeatmapHighlighterSerializer());
    module.addSerializer(ThreeColorHeatmapHighlighter.class, new ThreeColorHeatmapHighlighterSerializer());
    module.addSerializer(UniqueEntriesHighlighter.class, new UniqueEntriesHighlighterSerializer());
    module.addSerializer(ValueHighlighter.class, new ValueHighlighterSerializer());
    module.addSerializer(Date.class, new DateSerializer());
    module.addSerializer(Color.class, new ColorSerializer());
    return module;
  }

  public Map toJson(Object item) {
    return mapper.convertValue(item, Map.class);
  }

  public List toJsonList(Object item) {
    return mapper.convertValue(item, List.class);
  }

  public Map<Object, Object> serializeStringFormatForType(Map<ColumnType, TableDisplayStringFormat> stringFormatForType) {
    Map<String, Map> result = new LinkedHashMap<>();
    for (Map.Entry<ColumnType, TableDisplayStringFormat> pair : stringFormatForType.entrySet()) {
      result.put(pair.getKey().getType(), toJson(pair.getValue()));
    }
    Map<Object, Object> value = new LinkedHashMap<>();
    value.put(STRING_FORMAT_FOR_TYPE, result);
    return value;
  }

  public Map<Object, Object> serializeAlignmentForColumn(Map<String, TableDisplayAlignmentProvider> alignmentForColumn) {
    Map<String, Object> result = new LinkedHashMap<>();
    for (Map.Entry<String, TableDisplayAlignmentProvider> pair : alignmentForColumn.entrySet()) {
      result.put(pair.getKey(), pair.getValue().toString());
    }
    Map<Object, Object> value = new LinkedHashMap<>();
    value.put(ALIGNMENT_FOR_COLUMN, result);
    return value;
  }

  public Map<Object, Object> serializeStringFormatForColumn(Map<String, TableDisplayStringFormat> stringFormatForColumn) {
    Map<String, Object> result = new LinkedHashMap<>();
    for (Map.Entry<String, TableDisplayStringFormat> pair : stringFormatForColumn.entrySet()) {
      result.put(pair.getKey(), toJson(pair.getValue()));
    }
    Map<Object, Object> value = new LinkedHashMap<>();
    value.put(STRING_FORMAT_FOR_COLUMN, result);
    return value;
  }

  public Map<Object, Object> serializeRendererForType(Map<ColumnType, TableDisplayCellRenderer> rendererForType) {
    Map<String, Object> result = new LinkedHashMap<>();
    for (Map.Entry<ColumnType, TableDisplayCellRenderer> pair : rendererForType.entrySet()) {
      result.put(pair.getKey().getType(), toJson(pair.getValue()));
    }
    Map<Object, Object> value = new LinkedHashMap<>();
    value.put(RENDERER_FOR_TYPE, result);
    return value;
  }

  public Map<Object, Object> serializeRendererForColumn(Map<String, TableDisplayCellRenderer> rendererMap) {
    Map<String, Object> result = new LinkedHashMap<>();
    for (Map.Entry<String, TableDisplayCellRenderer> pair : rendererMap.entrySet()) {
      result.put(pair.getKey(), toJson(pair.getValue()));
    }
    Map<Object, Object> value = new LinkedHashMap<>();
    value.put(RENDERER_FOR_COLUMN, result);
    return value;
  }

  public Map<Object, Object> serializeAlignmentForType(Map<ColumnType, TableDisplayAlignmentProvider> map) {
    Map<String, Object> result = new LinkedHashMap<>();
    for (Map.Entry<ColumnType, TableDisplayAlignmentProvider> pair : map.entrySet()) {
      result.put(pair.getKey().toString(), pair.getValue().toString());
    }
    Map<Object, Object> value = new LinkedHashMap<>();
    value.put(ALIGNMENT_FOR_TYPE, result);
    return value;
  }

  public Map<Object, Object> serializeColumnsFrozen(Map<String, Boolean> map) {
    Map<String, Object> result = new LinkedHashMap<>();
    for (Map.Entry<String, Boolean> pair : map.entrySet()) {
      result.put(pair.getKey(), pair.getValue());
    }
    Map<Object, Object> value = new LinkedHashMap<>();
    value.put(COLUMNS_FROZEN, result);
    return value;
  }

  public Map<Object, Object> serializeColumnsVisible(Map<String, Boolean> map) {
    Map<String, Object> result = new LinkedHashMap<>();
    for (Map.Entry<String, Boolean> pair : map.entrySet()) {
      result.put(pair.getKey(), pair.getValue());
    }
    Map<Object, Object> value = new LinkedHashMap<>();
    value.put(COLUMNS_VISIBLE, result);
    return value;
  }

  public Map<Object, Object> serializeCellHighlighters(List<TableDisplayCellHighlighter> list) {
    List result = new ArrayList();
    for (TableDisplayCellHighlighter item : list) {
      result.add(toJson(item));
    }
    Map<Object, Object> value = new LinkedHashMap<>();
    value.put(CELL_HIGHLIGHTERS, result);
    return value;
  }

  public Map<Object, Object> serializeColumnOrder(List<String> list) {
    List result = new ArrayList();
    for (String item : list) {
      result.add(item);
    }
    Map<Object, Object> value = new LinkedHashMap<>();
    value.put(COLUMN_ORDER, result);
    return value;
  }

  public Map<Object, Object> serializeTooltips(List<List<String>> list) {
    Map<Object, Object> value = new LinkedHashMap<>();
    value.put(TOOLTIPS, toJsonList(list));
    return value;
  }

  public Map<Object, Object> serializeDataFontSize(Integer dataFontSize) {
    Map<Object, Object> value = new LinkedHashMap<>();
    value.put(DATA_FONT_SIZE, dataFontSize);
    return value;
  }

  public Map<Object, Object> serializeHeaderFontSize(Integer headerFontSize) {
    Map<Object, Object> value = new LinkedHashMap<>();
    value.put(HEADER_FONT_SIZE, headerFontSize);
    return value;
  }

  public Map<Object, Object> serializeFontColor(List<List<Color>> list) {
    List<List<String>> result = new ArrayList<>();
    list.forEach(item -> {
      List<String> elements = new ArrayList<>();
      item.forEach(x -> elements.add(mapper.convertValue(x, String.class)));
      result.add(elements);
    });
    Map<Object, Object> value = new LinkedHashMap<>();
    value.put(FONT_COLOR, result);
    return value;
  }

  public Map<Object, Object> serializeFilteredValues(List<List<?>> list) {
    List<List<String>> result = new ArrayList<>();
    list.forEach(item -> {
      List<String> elements = new ArrayList<>();
      item.forEach(x -> elements.add(mapper.convertValue(x, String.class)));
      result.add(elements);
    });
    Map<Object, Object> value = new LinkedHashMap<>();
    value.put(FILTERED_VALUES, result);
    return value;
  }

  public Map<Object, Object> serializeHeadersVertical(boolean headersVertical) {
    Map<Object, Object> value = new LinkedHashMap<>();
    value.put(HEADERS_VERTICAL, headersVertical);
    return value;
  }

  public Map<Object, Object> serializeRowsToShow(RowsToShow rowsToShow) {
    Map<Object, Object> value = new LinkedHashMap<>();
    value.put(ROWS_TO_SHOW, rowsToShow.getRows());
    return value;
  }

  public Map<Object, Object> serializeHasIndex(String hasIndex) {
    Map<Object, Object> value = new LinkedHashMap<>();
    value.put(HAS_INDEX, hasIndex);
    return value;
  }

  public Map<Object, Object> serializeTimeZone(String timeZone) {
    Map<Object, Object> value = new LinkedHashMap<>();
    value.put(TIME_ZONE, timeZone);
    return value;
  }

  public Map<Object, Object> serializeDoubleClickAction(String doubleClickTag, boolean hasDoubleClickAction) {
    Map<Object, Object> value = new LinkedHashMap<>();
    value.put(HAS_DOUBLE_CLICK_ACTION, hasDoubleClickAction);
    value.put(DOUBLE_CLICK_TAG, doubleClickTag);
    return value;
  }

  public Map<Object, Object> serializeValues(List list) {
    Map<Object, Object> result = new LinkedHashMap<>();
    result.put(VALUES, list);
    return result;
  }

  public Map<Object, Object> serializeValuesWithFonts(List values, Map<Object, Object> fonts) {
    Map<Object, Object> result = new LinkedHashMap<>();
    result.put(VALUES, values);
    result.putAll(fonts);
    return result;
  }

}
