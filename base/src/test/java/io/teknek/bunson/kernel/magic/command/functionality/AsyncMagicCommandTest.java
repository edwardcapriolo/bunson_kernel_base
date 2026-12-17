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
package io.teknek.bunson.kernel.magic.command.functionality;

import io.teknek.bunson.KernelTest;
import io.teknek.bunson.evaluator.EvaluatorResultTestWatcher;
import io.teknek.bunson.evaluator.EvaluatorTest;
import io.teknek.bunson.evaluator.SimpleEvaluationObjectFactory;
import io.teknek.bunson.kernel.Code;
import io.teknek.bunson.kernel.magic.command.CodeFactory;
import io.teknek.bunson.kernel.magic.command.MagicCommandConfigurationMock;
import io.teknek.bunson.kernel.msg.JupyterMessages;
import io.teknek.bunson.kernel.msg.MessageCreator;
import io.teknek.bunson.message.Message;
import io.teknek.bunson.widget.TestWidgetUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static io.teknek.bunson.MessageFactorTest.commMsg;
import static io.teknek.bunson.mimetype.MIMEContainer.MIME.TEXT_PLAIN;
import static org.assertj.core.api.Assertions.assertThat;

public class AsyncMagicCommandTest {

  public static final String CODE = "1+1";
  private KernelTest kernel;
  private EvaluatorTest.BeakexClientTestImpl bunsonXClient;
  private CodeFactory codeFactory;

  @BeforeEach
  public void setUp() throws Exception {
    bunsonXClient = new EvaluatorTest.BeakexClientTestImpl();
    EvaluatorTest evaluator = new EvaluatorTest(bunsonXClient);
    this.kernel = new KernelTest("id2", evaluator, MessageCreator.get(), new MagicCommandConfigurationMock());
    codeFactory = new CodeFactory(MessageCreator.get(), SimpleEvaluationObjectFactory.get());
  }

  @Test
  public void returnResult() throws InterruptedException {
    Optional<Message> result = evaluateInAsync();
    assertThat(result.isPresent());
    assertThat(TestWidgetUtils.getData(result.get()).get(TEXT_PLAIN)).isEqualTo(CODE);
  }

  @Test
  public void closeCancelButton() throws InterruptedException {
    evaluateInAsync();
    assertThat(kernel.getPublishedMessages().stream().anyMatch(m -> m.type().equals(JupyterMessages.COMM_CLOSE))).isTrue();
  }

  private Optional<Message> evaluateInAsync() throws InterruptedException {
    String allCode = AsyncMagicCommand.ASYNC + "\n"
            + CODE;
    Code code = codeFactory.create(allCode, commMsg(), kernel);
    //when
    code.execute(kernel, 1);
    //then
    return EvaluatorResultTestWatcher.waitForResult(kernel);
  }

  @Test
  public void tagOption() throws InterruptedException {
    String allCode = AsyncMagicCommand.ASYNC + " --then tag1\n"
            + CODE;
    Code code = codeFactory.create(allCode, commMsg(), kernel);
    //when
    code.execute(kernel, 1);
    //then
    Optional<String> tag = EvaluatorResultTestWatcher.waitForProperty(() -> {
      String lastRunByTag = bunsonXClient.getLastRunByTag();
      return Optional.ofNullable(lastRunByTag);
    });
    assertThat(tag.get()).isEqualTo("tag1");
  }

}