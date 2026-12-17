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
import io.teknek.bunson.chart.xychart.Plot;
import io.teknek.bunson.message.Message;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.teknek.bunson.widget.BunsonWidget.MODEL;
import static io.teknek.bunson.widget.TestWidgetUtils.getValueForProperty;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TabbedOutputContainerLayoutManagerTest {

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
  public void shouldSendChildModel() throws Exception {
    //given
    TabbedOutputContainerLayoutManager layout = new TabbedOutputContainerLayoutManager();
    OutputContainer outputContainer = new OutputContainer();
    outputContainer.setLayoutManager(layout);
    outputContainer.addItem(new Plot(), "1990/01");
    //when
    outputContainer.display();
    //then
    Map model = getValueForProperty(plotUpdateMsg(), MODEL, Map.class);
    assertTrue(model != null, "Child model should be sent.");
  }

  private Message plotUpdateMsg() {
    return kernel.getPublishedMessages().get(4);
  }

}
