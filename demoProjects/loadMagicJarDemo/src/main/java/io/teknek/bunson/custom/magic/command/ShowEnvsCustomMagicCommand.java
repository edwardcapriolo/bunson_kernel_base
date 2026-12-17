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
package io.teknek.bunson.custom.magic.command;

import io.teknek.bunson.kernel.magic.command.MagicCommandExecutionParam;
import io.teknek.bunson.kernel.magic.command.MagicCommandFunctionality;
import io.teknek.bunson.kernel.magic.command.functionality.MagicCommandUtils;
import io.teknek.bunson.kernel.magic.command.outcome.MagicCommandOutcomeItem;
import io.teknek.bunson.kernel.magic.command.outcome.MagicCommandOutput;
import io.teknek.bunson.kernel.msg.MessageCreator;
import io.teknek.bunson.mimetype.MIMEContainer;

import static io.teknek.bunson.mimetype.MIMEContainer.Text;

public class ShowEnvsCustomMagicCommand implements MagicCommandFunctionality {

  private static final String SHOW_ENVS = "%showEnvs";

  @Override
  public String getMagicCommandName() {
    return SHOW_ENVS;
  }

  @Override
  public boolean matchCommand(String command) {
    String[] commandParts = MagicCommandUtils.splitPath(command);
    return commandParts.length > 0 && commandParts[0].equals(SHOW_ENVS);
  }

  @Override
  public MagicCommandOutcomeItem execute(MagicCommandExecutionParam param) {
    MIMEContainer result = Text(System.getenv());
    return new MagicCommandOutput(MagicCommandOutcomeItem.Status.OK, result.getData().toString(), MessageCreator.get());
  }

}
