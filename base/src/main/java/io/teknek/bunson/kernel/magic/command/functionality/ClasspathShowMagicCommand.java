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

import io.teknek.bunson.kernel.KernelFunctionality;
import io.teknek.bunson.kernel.MessageCreatorService;
import io.teknek.bunson.kernel.magic.command.MagicCommandExecutionParam;
import io.teknek.bunson.kernel.magic.command.outcome.MagicCommandOutput;
import io.teknek.bunson.kernel.msg.MessageCreator;
import io.teknek.bunson.mimetype.MIMEContainer;

import static io.teknek.bunson.kernel.magic.command.functionality.ClasspathMagicCommandInfo.CLASSPATH;
import static io.teknek.bunson.mimetype.MIMEContainer.Text;

public class ClasspathShowMagicCommand extends ClasspathMagicCommand {

  public static final String CLASSPATH_SHOW = CLASSPATH;

  public ClasspathShowMagicCommand(KernelFunctionality kernel, MessageCreatorService messageCreatorService) {
    super(kernel, messageCreatorService);
  }

  @Override
  public String getMagicCommandName() {
    return CLASSPATH_SHOW;
  }

  @Override
  public boolean matchCommand(String command) {
    String[] commandParts = MagicCommandUtils.splitPath(command);
    return commandParts.length == 1 && commandParts[0].equals(CLASSPATH_SHOW);
  }

  @Override
  public MagicCommandOutput execute(MagicCommandExecutionParam param) {
    MIMEContainer result = Text(kernel.getClasspath());
    return new MagicCommandOutput(MagicCommandOutput.Status.OK, result.getData().toString(), MessageCreator.get());
  }
}
