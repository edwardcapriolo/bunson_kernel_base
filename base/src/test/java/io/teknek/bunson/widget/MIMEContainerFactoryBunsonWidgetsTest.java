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

import io.teknek.bunson.MIMEContainerFactory;
import io.teknek.bunson.kernel.comm.Comm;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import io.teknek.bunson.message.Message;

import java.util.Map;

import static io.teknek.bunson.kernel.msg.JupyterMessages.COMM_OPEN;
import static io.teknek.bunson.widget.TestWidgetUtils.getValueForProperty;
import static io.teknek.bunson.widget.Widget.DISPLAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class MIMEContainerFactoryBunsonWidgetsTest {

  @Test
  public void shouldSend3MessagesForAllClassesWhichImplementInternalWidgetInterface() throws Exception {
    new BunsonWidgetTestRunner().test((clazz, groovyKernel) -> {
      //give
      Widget internalWidget = clazz.newInstance();
      //when
      MIMEContainerFactory.createMIMEContainers(internalWidget);
      //then
      assertEquals(groovyKernel.getPublishedMessages().size(), 3, "Should be 3 messages for " + clazz);
      assertThat(groovyKernel.getPublishedMessages().size()).isEqualTo(3);
      verifyOpenMsg(groovyKernel.getPublishedMessages().get(0), clazz);
      verifyModelMsg(groovyKernel.getPublishedMessages().get(1), clazz);
      verifyDisplayMsg(groovyKernel.getPublishedMessages().get(2), clazz);
    });
  }

  private void verifyOpenMsg(Message message, Class clazz) {
    assertEquals(message.getHeader().getType(), COMM_OPEN.getName(), "Type is not equal to COMM_OPEN for  " + clazz);
  }

  private void verifyDisplayMsg(Message message, Class clazz) {
    Map data = TestWidgetUtils.getData(message);
    assertEquals(data.get(Comm.METHOD), DISPLAY, "Method is not equal to DISPLAY for  " + clazz);
  }

  private void verifyModelMsg(Message message, Class clazz) {
    String model = getValueForProperty(message, BunsonWidget.MODEL, String.class);
    Assertions.assertNotNull("Model should not be null for  " + clazz, model);
  }


}
