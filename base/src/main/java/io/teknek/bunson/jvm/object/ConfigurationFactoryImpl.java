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
package io.teknek.bunson.jvm.object;

import io.teknek.bunson.SimpleOutputHandler;
import io.teknek.bunson.jvm.threads.BunsonOutputHandler;
import io.teknek.bunson.jvm.threads.BxInputStream;
import io.teknek.bunson.jvm.threads.InputRequestMessageFactoryImpl;
import io.teknek.bunson.kernel.KernelFunctionality;
import io.teknek.bunson.message.Message;

public class ConfigurationFactoryImpl implements ConfigurationFactory {
  private KernelFunctionality kernel;
  private Message message;
  private int executionCount;

  public ConfigurationFactoryImpl(KernelFunctionality kernel, Message message, int executionCount) {
    this.kernel = kernel;
    this.message = message;
    this.executionCount = executionCount;
  }

  @Override
  public Configuration create(EvaluationObject seo) {
    BxInputStream stdin = new BxInputStream(kernel, new InputRequestMessageFactoryImpl());
    BunsonOutputHandler stdout = new SimpleOutputHandler(false, kernel.getExecutionResultSender(), seo);
    BunsonOutputHandler stderr = new SimpleOutputHandler(true, kernel.getExecutionResultSender(), seo);
    return new Configuration(stdin, stdout, stderr, kernel.getExecutionResultSender(), message, executionCount);
  }
}
