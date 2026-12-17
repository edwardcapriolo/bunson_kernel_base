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
package io.teknek.bunson;


public class BunsonClientManager {

  public static String BUNSON_X_CLIENT_MANAGER_PATH = BunsonClientManager.class.getName();
  public static String BUNSON_X_CLIENT_MANAGER_GET = BunsonClientManager.class.getSimpleName() + ".get()";
  public static String BUNSON_X_CLIENT_MANAGER = BunsonClientManager.class.getName() + ".get()";

  private static BunsonClient bunsonXClientInst;

  public static BunsonClient register(BunsonClient bunsonXClient) {
    bunsonXClientInst = bunsonXClient;
    return bunsonXClientInst = bunsonXClient;
  }

  public static BunsonClient get() {
    return bunsonXClientInst;
  }

}
