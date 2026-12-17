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
package io.teknek.bunson.widget;

import io.teknek.bunson.KernelTest;
import io.teknek.bunson.kernel.KernelManager;
import io.teknek.bunson.KernelTestFactory;
import io.teknek.bunson.kernel.msg.JupyterMessages;
import io.teknek.bunson.message.Message;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.teknek.bunson.kernel.comm.Comm.COMM_ID;
import static io.teknek.bunson.widget.TestWidgetUtils.getContent;
import static io.teknek.bunson.widget.TestWidgetUtils.getData;
import static org.assertj.core.api.Assertions.assertThat;

public class DisplayWidgetTest {

  private KernelTest groovyKernel;

  @BeforeEach
  public void setUp() throws Exception {
    groovyKernel = KernelTestFactory.getKernel();
    KernelManager.register(groovyKernel);
  }

  @AfterEach
  public void tearDown() throws Exception {
    KernelManager.register(null);
  }

  @Test
  public void shouldSendCommOpenWhenCreate() throws Exception {
    //given
    IntSlider widget = new IntSlider();
    groovyKernel.clearPublishedMessages();
    //when
    widget.display();
    //then
    verifyCommDisplayMsg(widget);
  }

  private void verifyCommDisplayMsg(IntSlider widget) {
    assertThat(groovyKernel.getPublishedMessages().size()).isEqualTo(1);
    Message message = groovyKernel.getPublishedMessages().get(0);
    assertThat(getData(message).get(Widget.APPLICATION_VND_JUPYTER_WIDGET_VIEW_JSON)).isNotNull();
    assertThat(message.type()).isEqualTo(JupyterMessages.DISPLAY_DATA);
    assertThat(getContent(message).get(COMM_ID)).isNull();
  }
}