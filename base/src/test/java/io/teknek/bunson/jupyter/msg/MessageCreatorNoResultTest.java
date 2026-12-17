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
package io.teknek.bunson.jupyter.msg;

import io.teknek.bunson.KernelTest;
import io.teknek.bunson.KernelTestFactory;
import io.teknek.bunson.MessageFactorTest;
import io.teknek.bunson.jvm.object.OutputCell;
import io.teknek.bunson.jvm.object.SimpleEvaluationObject;
import io.teknek.bunson.kernel.magic.command.MagicCommandConfigurationMock;
import io.teknek.bunson.kernel.msg.JupyterMessages;
import io.teknek.bunson.kernel.msg.MessageCreator;
import io.teknek.bunson.kernel.msg.MessageHolder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class MessageCreatorNoResultTest {

  KernelTest kernel;

  @BeforeEach
  public void setUp() throws Exception {
    kernel = KernelTestFactory.getKernel();
  }

  @Test
  public void noResult() throws Exception {
    //given
    SimpleEvaluationObject seo = new SimpleEvaluationObject("code", new KernelTest.SeoConfigurationFactoryMock(kernel, MessageFactorTest.commMsg(), MessageCreator.get(), new MagicCommandConfigurationMock()));
    seo.finished(OutputCell.HIDDEN);
    //when
    List<MessageHolder> messages = MessageCreator.get().createMessage(seo);
    //then
    messages.forEach(m -> assertThat(JupyterMessages.EXECUTE_RESULT).isNotEqualTo(m.getMessage().type()));
  }
}