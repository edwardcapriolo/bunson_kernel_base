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
package io.teknek.bunson.kernel.restserver.impl;

import io.teknek.bunson.kernel.GroupName;
import io.teknek.bunson.kernel.KernelFunctionality;
import io.teknek.bunson.kernel.MagicKernelManager;
import io.teknek.bunson.kernel.restserver.BunsonServer;
import io.teknek.bunson.kernel.restserver.RESTAction;
import io.javalin.Javalin;
import io.javalin.http.Handler;

import static io.teknek.bunson.BunsonClient.CODE_CELL_PATH;
import static io.teknek.bunson.BunsonClient.URL_ARG;
import static io.teknek.bunson.kernel.comm.GetCodeCellsHandler.INSTANCE;
import static io.teknek.bunson.kernel.magic.command.functionality.AsyncMagicCommand.CANCEL_EXECUTION;

public abstract class BunsonServerJavalin implements BunsonServer {

  private Javalin app = null;
  private Integer freePort;
  private GetUrlArgHandler urlArgHandler;

  public BunsonServerJavalin(GetUrlArgHandler urlArgHandler) {
    this.urlArgHandler = urlArgHandler;
  }

  @Override
  public synchronized BunsonServer get(KernelFunctionality kernel) {
    if (app == null) {
      app = createServer(kernel);
    }
    return this;
  }

  private Javalin createServer(KernelFunctionality kernel) {
    this.freePort = MagicKernelManager.findFreePort();
    Javalin server = Javalin.create(config -> config.showJavalinBanner = false)
            .start(this.freePort);
    doCreateMapping(server, kernel);
    return server;
  }

  @Override
  public String getURL() {
    return String.format("http://localhost:%s/", freePort);
  }

  private void doCreateMapping(Javalin server, KernelFunctionality kernel) {
    mappingsForAllKernels(server, kernel);
    createMapping(server, kernel);
  }

  private void mappingsForAllKernels(Javalin server, KernelFunctionality kernel) {
    server.post(CODE_CELL_PATH, ctx -> {
      String body = ctx.body();
      INSTANCE.handle(body);
    });
    server.post(CANCEL_EXECUTION+"/:groupname", ctx -> {
      kernel.cancelExecution(GroupName.of(ctx.pathParam("groupname")));
    });

    server.post(URL_ARG, ctx -> {
      String body = ctx.body();
      urlArgHandler.handle(body);
    });
  }

  public abstract void createMapping(Javalin app, KernelFunctionality kernel);

  @Override
  public void addPostMapping(String path, RESTAction restAction) {
    app.post(path, handleBackground(restAction));
  }

  private Handler handleBackground(RESTAction restAction) {
    return ctx -> {
      restAction.run(new ContextJavalin(ctx));
      ctx.result("ok");
    };
  }
}
