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
package io.teknek.bunson.widget.strings;

import io.teknek.bunson.KernelTest;
import io.teknek.bunson.KernelTestFactory;
import io.teknek.bunson.jupyter.SearchMessages;
import io.teknek.bunson.kernel.KernelManager;
import io.teknek.bunson.kernel.comm.Comm;
import io.teknek.bunson.message.Message;
import io.teknek.bunson.widget.Password;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Map;

import static io.teknek.bunson.kernel.msg.JupyterMessages.COMM_OPEN;
import static io.teknek.bunson.widget.Layout.IPY_MODEL;
import static io.teknek.bunson.widget.Layout.LAYOUT;
import static io.teknek.bunson.widget.TestWidgetUtils.getState;
import static io.teknek.bunson.widget.TestWidgetUtils.verifyMsgForProperty;
import static io.teknek.bunson.widget.TestWidgetUtils.verifyTypeMsg;
import static io.teknek.bunson.widget.Widget.MODEL_MODULE;
import static io.teknek.bunson.widget.Widget.MODEL_NAME;
import static io.teknek.bunson.widget.Widget.VIEW_MODULE;
import static io.teknek.bunson.widget.Widget.VIEW_NAME;
import static org.assertj.core.api.Assertions.assertThat;

public class PasswordTest {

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
        //when
        new Password();
        //then
        verifyPasswordField(
                groovyKernel.getPublishedMessages(),
                Password.MODEL_NAME_VALUE,
                Password.MODEL_MODULE_VALUE,
                Password.VIEW_NAME_VALUE,
                Password.VIEW_MODULE_VALUE
        );
    }

    @Test
    public void shouldSendCommMsgWhenValueChange() throws Exception {
        //given
        Password widget = password();
        //when
        widget.setValue("1");
        //then
        verifyMsgForProperty(groovyKernel, Password.VALUE, "1");
    }

    private Password password() throws NoSuchAlgorithmException {
        Password widget = new Password();
        groovyKernel.clearPublishedMessages();
        return widget;
    }

    public static void verifyPasswordField(
            List<Message> messages,
            String modelNameValue,
            String modelModuleValue,
            String viewNameValue,
            String viewModuleValue
    ) {
        Message widget = SearchMessages.getListWidgetsByViewName(messages, viewNameValue).get(0);
        Message layout = SearchMessages.getLayoutForWidget(messages, widget);

        verifyTypeMsg(widget,COMM_OPEN);
        Map data = getState(widget);
        assertThat(data.get(LAYOUT)).isEqualTo(IPY_MODEL + layout.getContent().get(Comm.COMM_ID));
        assertThat(data.get(MODEL_NAME)).isEqualTo(modelNameValue);
        assertThat(data.get(MODEL_MODULE)).isEqualTo(modelModuleValue);
        assertThat(data.get(VIEW_NAME)).isEqualTo(viewNameValue);
        assertThat(data.get(VIEW_MODULE)).isEqualTo(viewModuleValue);
    }
}
