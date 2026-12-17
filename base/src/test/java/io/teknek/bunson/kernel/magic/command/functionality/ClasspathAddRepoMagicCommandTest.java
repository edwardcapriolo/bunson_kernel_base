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
package io.teknek.bunson.kernel.magic.command.functionality;

import io.teknek.bunson.KernelTest;
import io.teknek.bunson.evaluator.EvaluatorResultTestWatcher;
import io.teknek.bunson.evaluator.EvaluatorTest;
import io.teknek.bunson.evaluator.SimpleEvaluationObjectFactory;
import io.teknek.bunson.kernel.Code;
import io.teknek.bunson.kernel.magic.command.CodeFactory;
import io.teknek.bunson.kernel.magic.command.MagicCommandConfigurationMock;
import io.teknek.bunson.kernel.msg.MessageCreator;
import io.teknek.bunson.message.Message;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.teknek.bunson.MessageFactorTest.commMsg;
import static io.teknek.bunson.kernel.magic.command.functionality.ClasspathAddRepoMagicCommand.ADDED_NEW_REPO;
import static io.teknek.bunson.kernel.magic.command.functionality.ClasspathAddRepoMagicCommand.CLASSPATH_CONFIG_RESOLVER;
import static io.teknek.bunson.kernel.magic.command.functionality.ClasspathAddRepoMagicCommand.MVN_LOCAL;
import static org.assertj.core.api.Assertions.assertThat;

public class ClasspathAddRepoMagicCommandTest {

  private KernelTest kernel;
  private EvaluatorTest evaluator;
  private CodeFactory codeFactory;

  @BeforeEach
  public void setUp() throws Exception {
    this.evaluator = new EvaluatorTest();
    this.kernel = new KernelTest("id2", evaluator, MessageCreator.get(), new MagicCommandConfigurationMock());
    codeFactory = new CodeFactory(MessageCreator.get(), SimpleEvaluationObjectFactory.get());
  }

  @AfterEach
  public void tearDown() throws Exception {
    kernel.exit();
  }

  public void addMvnLocal() {
    //given
    String allCode = CLASSPATH_CONFIG_RESOLVER + " " + MVN_LOCAL;
    Code code = codeFactory.create(allCode, commMsg(), kernel);
    //when
    code.execute(kernel, 1);
    //then
    List<Message> std = EvaluatorResultTestWatcher.getStdouts(kernel.getPublishedMessages());
    String text = (String) std.get(0).getContent().get("text");
    assertThat(text).contains(ADDED_NEW_REPO + MVN_LOCAL);
  }

  @Test
  public void addMvnLocalShouldReturnWarningWhenLocalMavenRepositoryNotExist() {
    //given
    try {
      BunsonSystemProperty.fixUserHome("/home/xxx");
      String allCode = CLASSPATH_CONFIG_RESOLVER + " " + MVN_LOCAL;
      Code code = codeFactory.create(allCode, commMsg(), kernel);
      //when
      code.execute(kernel, 1);
      //then
      List<Message> std = EvaluatorResultTestWatcher.getStdouts(kernel.getPublishedMessages());
      String text = (String) std.get(0).getContent().get("text");
      assertThat(text).contains("Warning: directory");
    } finally {
      BunsonSystemProperty.setSystemUserHome();
    }
  }

  @Test
  public void addExternalRepo() {
    //given
    String allCode = CLASSPATH_CONFIG_RESOLVER + " " + "externalRepo http://someExternalRepo";
    Code code = codeFactory.create(allCode, commMsg(), kernel);
    //when
    code.execute(kernel, 1);
    //then
    List<Message> std = EvaluatorResultTestWatcher.getStdouts(kernel.getPublishedMessages());
    String text = (String) std.get(0).getContent().get("text");
    assertThat(text).contains(ADDED_NEW_REPO + "externalRepo");
  }

}
