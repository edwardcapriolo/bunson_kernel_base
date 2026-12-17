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
package io.teknek.bunson;

import io.teknek.bunson.evaluator.InternalVariable;
import io.teknek.bunson.jvm.object.SimpleEvaluationObject;
import io.teknek.bunson.kernel.KernelManager;
import io.teknek.bunson.kernel.magic.command.MagicCommandConfigurationMock;
import io.teknek.bunson.kernel.msg.MessageCreator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.teknek.bunson.MessageFactorTest.commMsg;
import static org.assertj.core.api.Assertions.assertThat;

public class NamespaceClientShowProgressReportingTest {

  private NamespaceClient namespaceClient;
  private KernelTest kernel;

  @BeforeEach
  public void setUp() {
    namespaceClient = new NamespaceClient(new AutotranslationServiceTestMock(), new DefaultBunsonJsonSerializer(), new BunsonCommRepositoryMock());
    kernel = KernelTestFactory.getKernel();
    KernelManager.register(kernel);
  }

  @AfterEach
  public void tearDown() throws Exception {
    kernel.exit();
    KernelManager.register(null);
  }

  @Test
  public void updateProgressReporting() throws Exception {
    //given
    SimpleEvaluationObject code = new SimpleEvaluationObject("code", new KernelTest.SeoConfigurationFactoryMock(kernel, commMsg(), MessageCreator.get(), new MagicCommandConfigurationMock()));
    InternalVariable.setValue(code);
    //when
    namespaceClient.showProgressUpdate("msg1", 20);
    namespaceClient.showProgressUpdate("msg2", 40);
    //then
    assertThat(kernel.getPublishedMessages()).isNotEmpty();
  }

}