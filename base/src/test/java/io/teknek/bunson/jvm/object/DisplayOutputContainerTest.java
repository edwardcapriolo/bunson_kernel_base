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
package io.teknek.bunson.jvm.object;

import io.teknek.bunson.kernel.KernelManager;
import io.teknek.bunson.KernelTest;
import io.teknek.bunson.KernelTestFactory;
import io.teknek.bunson.ResourceLoaderTest;
import io.teknek.bunson.chart.xychart.SimpleTimePlot;
import io.teknek.bunson.jupyter.SearchMessages;
import io.teknek.bunson.kernel.comm.Comm;
import io.teknek.bunson.message.Message;
import io.teknek.bunson.table.TableDisplay;
import io.teknek.bunson.widget.Tab;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static io.teknek.bunson.widget.TestWidgetUtils.getState;
import static io.teknek.bunson.widget.TestWidgetUtils.getValueForProperty;
import static io.teknek.bunson.widget.TestWidgetUtils.verifyDisplayMsg;
import static io.teknek.bunson.widget.TestWidgetUtils.verifyInternalOpenCommMsg;
import static io.teknek.bunson.widget.Widget.VIEW_NAME;
import static org.assertj.core.api.Assertions.assertThat;

public class DisplayOutputContainerTest {

  private KernelTest kernel;

  @BeforeEach
  public void setUp() throws Exception {
    kernel = KernelTestFactory.getKernel();
    KernelManager.register(kernel);
  }

  @AfterEach
  public void tearDown() throws Exception {
    KernelManager.register(null);
  }


  @Test
  public void display_shouldAddMapToOutputContainer() throws Exception {
    //given
    List<Map<String, Object>> values = ResourceLoaderTest.readAsList("tableRowsTest.csv");
    OutputContainer oc = new OutputContainer();
    oc.leftShift(values.get(0));
    //when
    oc.display();
    //then
    verifyMap(kernel.getPublishedMessages());
  }

  private void verifyMap(List<Message> messages) {
    Message tableDisplay = SearchMessages.getListWidgetsByViewName(messages, TableDisplay.VIEW_NAME_VALUE).get(0);
    verifyInternalOpenCommMsg(tableDisplay, TableDisplay.MODEL_NAME_VALUE, TableDisplay.VIEW_NAME_VALUE);
    Message model = SearchMessages.getListByDataAttr(messages, Comm.METHOD, Comm.UPDATE).get(0);
    assertThat(getValueForProperty(model, "model", Map.class)).isNotEmpty();
    verifyDisplayMsg(messages);
  }

  @Test
  public void display_shouldDisplayOutputContainerWithTabLayout() throws Exception {
    //given
    List<Map<String, Object>> values = ResourceLoaderTest.readAsList("tableRowsTest.csv");
    OutputContainer oc = new OutputContainer();
    SimpleTimePlot simpleTimePlot = new SimpleTimePlot(values, Arrays.asList("m3", "y1"));
    oc.setLayoutManager(new TabbedOutputContainerLayoutManager());
    oc.addItem(simpleTimePlot, "Scatter with History");
    //when
    oc.display();
    //then
    verifyTabLayout(kernel.getPublishedMessages());
  }

  private void verifyTabLayout(List<Message> publishedMessages) {
    Message tab = SearchMessages.getListWidgetsByViewName(publishedMessages, Tab.VIEW_NAME_VALUE).get(0);
    Map data = getState(tab);
    assertThat(data.get(VIEW_NAME)).isEqualTo(Tab.VIEW_NAME_VALUE);
  }

}