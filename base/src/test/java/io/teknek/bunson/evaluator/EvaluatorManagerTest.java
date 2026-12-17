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

package io.teknek.bunson.evaluator;

import io.teknek.bunson.KernelTest;
import io.teknek.bunson.KernelTestFactory;
import io.teknek.bunson.jvm.object.EvaluationObject;
import io.teknek.bunson.jvm.object.SimpleEvaluationObject;
import io.teknek.bunson.kernel.GroupName;
import io.teknek.bunson.kernel.PlainCode;
import io.teknek.bunson.kernel.magic.command.MagicCommandConfigurationMock;
import io.teknek.bunson.kernel.msg.MessageCreator;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.teknek.bunson.MessageFactorTest.commMsg;

public class EvaluatorManagerTest {

  private EvaluatorTest evaluator;
  private static KernelTest kernel;

  @BeforeAll
  public static void setUpClass() throws Exception {
    kernel = KernelTestFactory.getKernel();
  }

  @BeforeEach
  public void setUp() throws Exception {
    evaluator = new EvaluatorTest();
  }

  @AfterEach
  public void tearDown() throws Exception {
    this.evaluator.exit();
  }

  @Test
  public void killAllThreads_callEvaluatorToKillAllThreads() throws Exception {
    //when
    evaluator.killAllThreads();
    //then
    Assertions.assertThat(evaluator.isCallKillAllThreads()).isTrue();
  }

  @Test
  public void cancelExecution() throws Exception {
    //when
    evaluator.cancelExecution(GroupName.generate());
    //then
    Assertions.assertThat(evaluator.isCallCancelExecution()).isTrue();
  }

  @Test
  public void exit_callEvaluatorToExit() throws Exception {
    //when
    evaluator.exit();
    //then
    Assertions.assertThat(evaluator.isCallExit()).isTrue();
  }

  @Test
  public void executeCode_callEvaluatorToEvaluate() {
    String code = "test code";
    EvaluationObject seo = SimpleEvaluationObjectFactory.get().createSeo(code, kernel, commMsg(), 5);
    //when
    evaluator.evaluate(seo, code);
    //then
    Assertions.assertThat(evaluator.getCode()).isEqualTo(code);
  }

}