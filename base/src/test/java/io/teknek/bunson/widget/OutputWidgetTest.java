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
package io.teknek.bunson.widget;

import io.teknek.bunson.kernel.KernelManager;
import io.teknek.bunson.KernelTest;
import io.teknek.bunson.KernelTestFactory;
import io.teknek.bunson.evaluator.EvaluatorResultTestWatcher;
import io.teknek.bunson.evaluator.InternalVariable;
import io.teknek.bunson.jvm.object.SimpleEvaluationObject;
import io.teknek.bunson.kernel.magic.command.MagicCommandConfigurationMock;
import io.teknek.bunson.kernel.msg.MessageCreator;
import io.teknek.bunson.message.Message;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.teknek.bunson.MessageFactorTest.commMsg;
import static io.teknek.bunson.widget.Output.OUTPUT_TYPE;
import static io.teknek.bunson.widget.TestWidgetUtils.getValueForProperty;
import static io.teknek.bunson.widget.TestWidgetUtils.verifyOpenCommMsg;
import static org.assertj.core.api.Assertions.assertThat;

public class OutputWidgetTest {

  private KernelTest groovyKernel;

  @BeforeEach
  public void setUp() throws Exception {
    groovyKernel = KernelTestFactory.getKernel();
    KernelManager.register(groovyKernel);
    submitCodeToExecution();
  }

  @AfterEach
  public void tearDown() throws Exception {
    KernelManager.register(null);
  }

  private Message submitCodeToExecution() {
    Message jupyterMessage = commMsg();
    SimpleEvaluationObject value = new SimpleEvaluationObject("output", new KernelTest.SeoConfigurationFactoryMock(groovyKernel, jupyterMessage, MessageCreator.get(), new MagicCommandConfigurationMock()));
    InternalVariable.setValue(value);
    return jupyterMessage;
  }

  @Test
  public void shouldSendCommOpenWhenCreate() throws Exception {
    //given
    //when
    new Output();
    //then
    verifyOpenCommMsg(groovyKernel.getPublishedMessages(), Output.MODEL_NAME_VALUE, Output.VIEW_NAME_VALUE);
  }

  @Test
  public void shouldSendCommMsgWhenAppendStdout() throws Exception {
    //given
    Output output = new Output();
    groovyKernel.clearPublishedMessages();
    //when
    output.appendStdout("Hello 1");
    //then
    Message streamMessage = EvaluatorResultTestWatcher.getStreamMessage(groovyKernel).get();
    assertThat(streamMessage.getContent().get(OUTPUT_TYPE)).isEqualTo(Output.STREAM.toString());
    assertThat(streamMessage.getContent().get(Output.NAME)).isEqualTo(Output.STDOUT);
    assertThat(streamMessage.getContent().get(Output.TEXT)).isEqualTo("Hello 1\n");
  }

  @Test
  public void shouldSendCommMsgWhenAppendStderr() throws Exception {
    //given
    Output output = new Output();
    groovyKernel.clearPublishedMessages();
    //when
    output.appendStderr("Error 1");
    //then
    Message streamMessage = EvaluatorResultTestWatcher.getStreamMessage(groovyKernel).get();
    assertThat(streamMessage.getContent().get(OUTPUT_TYPE)).isEqualTo(Output.STREAM.toString());
    assertThat(streamMessage.getContent().get(Output.NAME)).isEqualTo(Output.STDERR);
    assertThat(streamMessage.getContent().get(Output.TEXT)).isEqualTo("Error 1\n");
  }

  @Test
  public void shouldSendCommMsgClear() throws Exception {
    //given
    Output output = new Output();
    output.appendStderr("Error 1");
    groovyKernel.clearPublishedMessages();
    //when
    output.clearOutput();
    //then
    List value = getValueForProperty(groovyKernel, Output.OUTPUTS, List.class);
    assertThat(value).isEmpty();
  }

}