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
package io.teknek.bunson.kernel.magic.command;

import io.teknek.bunson.KernelTest;
import io.teknek.bunson.evaluator.EvaluatorResultTestWatcher;
import io.teknek.bunson.evaluator.EvaluatorTest;
import io.teknek.bunson.evaluator.SimpleEvaluationObjectFactory;
import io.teknek.bunson.kernel.Code;
import io.teknek.bunson.kernel.PlainCode;
import io.teknek.bunson.kernel.msg.MessageCreator;
import io.teknek.bunson.message.Message;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.teknek.bunson.MessageFactorTest.commMsg;
import static org.assertj.core.api.Assertions.assertThat;

public class MagicCommandResultOrderTest {

  public static final String DEMO_JAR = "demo.jar";
  public static final String DOC_CONTENTS_DEMO_RESOURCES_BUNSON_TEST_LIBRARY_JAR = "./src/test/resources/" + DEMO_JAR;
  private KernelTest kernel;
  private CodeFactory codeFactory;

  @BeforeEach
  public void setUp() throws Exception {
    this.kernel = new KernelTest("id2", new EvaluatorTest(), MessageCreator.get(), new MagicCommandConfigurationMock());
    codeFactory = new CodeFactory(MessageCreator.get(), SimpleEvaluationObjectFactory.get());
  }

  @AfterEach
  public void tearDown() throws Exception {
    kernel.exit();
  }

  @Test
  public void codeResultShouldBeLast() {
    //given
    String allCode = "" +
            "%classpath add jar " + DOC_CONTENTS_DEMO_RESOURCES_BUNSON_TEST_LIBRARY_JAR + "\n" +
            "%classpath\n" +
            "code code code";
    //when
    Code code = codeFactory.create(allCode, commMsg(), kernel);
    code.execute(kernel, 1);
    //then
    PlainCode actual = (PlainCode) code.getCodeFrames().get(2);
    assertThat(actual.getPlainCode()).isEqualTo("code code code");
  }

  @Test
  public void classpathAddJarShouldBeLast() {
    //given
    String allCode = "" +
            "%classpath\n" +
            "%classpath add jar " + DOC_CONTENTS_DEMO_RESOURCES_BUNSON_TEST_LIBRARY_JAR + "\n";
    Code code = codeFactory.create(allCode, commMsg(), kernel);
    //when
    code.execute(kernel, 1);
    //then
    MagicCommand actual = (MagicCommand) code.getCodeFrames().get(1);
    assertThat(actual.getCommand()).contains("%classpath add jar");
  }

  @Test
  public void classpathShouldBeLast() {
    //given
    String allCode = "" +
            "%classpath add jar " + DOC_CONTENTS_DEMO_RESOURCES_BUNSON_TEST_LIBRARY_JAR + "\n" +
            "%classpath";
    Code code = codeFactory.create(allCode, commMsg(), kernel);
    //when
    code.execute(kernel, 1);
    //then
    List<Message> std = EvaluatorResultTestWatcher.getStdouts(kernel.getPublishedMessages());
    String text = (String) std.get(0).getContent().get("text");
    assertThat(text).contains(DEMO_JAR);
  }
}
