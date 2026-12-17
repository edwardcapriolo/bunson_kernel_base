/*
 *  Copyright 2017 TWO SIGMA OPEN SOURCE, LLC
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
package io.teknek.bunson;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import static io.teknek.bunson.kernel.Utils.getAsString;

/**
 * @author konst
 */
public class DefaultJVMVariables {

  public static final String IMPORTS = "imports";
  public static final String CLASSPATH = "classpath";

  /**
   * Default imports
   */
  private final Set<String> IMPORT = new HashSet<>();

  /**
   * Default class path
   */
  private final Set<String> CLASS_PATH = new HashSet<>();

  public DefaultJVMVariables() {
    addImports(
            "java.io.*",
            "java.math.*",
            "java.net.*",
            "java.nio.file.*",
            "java.util.*",
            "java.util.concurrent.*",
            "java.util.function.*",
            "java.util.prefs.*",
            "java.util.regex.*",
            "java.util.stream.*",
            "io.teknek.bunson.NamespaceClient",
            "io.teknek.bunson.widget.OutputManager",
            "io.teknek.bunson.ClasspathManager",
            "io.teknek.bunson.chart.Color",
            "io.teknek.bunson.chart.GradientColor",
            "io.teknek.bunson.chart.legend.*",
            "io.teknek.bunson.chart.Filter",
            "io.teknek.bunson.chart.xychart.*",
            "io.teknek.bunson.chart.xychart.plotitem.*",
            "io.teknek.bunson.chart.categoryplot.*",
            "io.teknek.bunson.chart.categoryplot.plotitem.*",
            "io.teknek.bunson.chart.treemap.*",
            "io.teknek.bunson.chart.treemap.util.*",
            "net.sf.jtreemap.swing.*",
            "io.teknek.bunson.chart.histogram.*",
            "io.teknek.bunson.chart.heatmap.HeatMap",
            //"io.teknek.bunson.bunson.easyform.*",
            //"io.teknek.bunson.bunson.easyform.formitem.*",
            "io.teknek.bunson.easyform.EasyForm",
            "io.teknek.bunson.table.*",
            "io.teknek.bunson.fileloader.CSV",
            "io.teknek.bunson.jvm.object.OutputContainer",
            "io.teknek.bunson.jvm.object.TabbedOutputContainerLayoutManager",
            "io.teknek.bunson.jvm.object.GridOutputContainerLayoutManager",
            "io.teknek.bunson.jvm.object.CyclingOutputContainerLayoutManager",
            "io.teknek.bunson.jvm.object.OutputCell",
            "io.teknek.bunson.table.renderer.TableDisplayCellRenderer",
            "io.teknek.bunson.table.format.TableDisplayStringFormat",
            "io.teknek.bunson.table.highlight.TableDisplayCellHighlighter",
            "io.teknek.bunson.table.highlight.ThreeColorHeatmapHighlighter",
            "static io.teknek.bunson.Display.display",
            "io.teknek.bunson.kernel.KernelInfo",
            "io.teknek.bunson.kernel.magic.command.BxMavenManager",
            "io.teknek.bunson.table.TableDisplayLoadingMode"

    );
  }

  public void addImports(String... input) {
    IMPORT.addAll(Arrays.asList(input));
  }

  public void addImports(Collection<String> input) {
    IMPORT.addAll(input);
  }

  public void removeImports(String... input) {
    IMPORT.removeAll(Arrays.asList(input));
  }

  public void removeImports(Collection<String> input) {
    IMPORT.removeAll(input);
  }

  public void addClassPath(String... input) {
    CLASS_PATH.addAll(Arrays.asList(input));
  }

  public void addClassPath(Collection<String> input) {
    CLASS_PATH.addAll(input);
  }

  public void removeClassPath(String... input) {
    CLASS_PATH.removeAll(Arrays.asList(input));
  }

  public void removeClassPath(Collection<String> input) {
    CLASS_PATH.removeAll(input);
  }

  public String[] getImportsAsArray() {
    return getArray(IMPORT);
  }

  public String getImportsAsString() {
    return getAsString(IMPORT);
  }

  public Collection<String> getImports() {
    return IMPORT;
  }

  public String[] getClassPathAsArray() {
    return getArray(CLASS_PATH);
  }

  public String getClassPathAsString() {
    return getAsString(CLASS_PATH);
  }

  public Collection<String> getClassPath() {
    return CLASS_PATH;
  }

  private static String[] getArray(Set<String> input) {
    String[] ret = null;
    if (input != null) {
      ret = input.toArray(new String[input.size()]);
    } else {
      ret = new String[0];
    }
    return ret;
  }

}
