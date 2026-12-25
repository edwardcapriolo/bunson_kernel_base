<!--
    Copyright 2020 TWO SIGMA OPEN SOURCE, LLC

    Licensed under the Apache License, Version 2.0 (the "License");
    you may not use this file except in compliance with the License.
    You may obtain a copy of the License at

           http://www.apache.org/licenses/LICENSE-2.0

    Unless required by applicable law or agreed to in writing, software
    distributed under the License is distributed on an "AS IS" BASIS,
    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
    See the License for the specific language governing permissions and
    limitations under the License.
-->

<img width="900" alt="Bunson burner wearing glasses" src="docs/images/bunson-banner.svg">

# Bunson: Bunson extensions for Jupyter - kernel base

Bunson is a collection of JVM kernels and interactive widgets for
plotting, tables, autotranslation, and other extensions to Jupyter
Notebook.

This repository contains base functionalities common among Bunson
supported JVM kernels.

For more information, see [Bunson on OpenJ](https://openj.ai/bunson.html).


### Build and Install (Java 17+)

```
./gradlew clean install
```

The build targets Java 25 by default and is also verified with Java 17. Select
the compatibility toolchain with `-PjavaVersion=17`. Gradle is provided by the
wrapper; no system Gradle installation is required.

## Related repositories:
* [clojure kernel](https://github.com/twosigma/bunson_kernel_clojure)
* [groovy kernel](https://github.com/twosigma/bunson_kernel_groovy)
* [java kernel](https://github.com/edwardcapriolo/bunson_kernel_java)
* [kotlin kernel](https://github.com/twosigma/bunson_kernel_kotlin)
* [scala kernel](https://github.com/twosigma/bunson_kernel_scala)
* [sql kernel](https://github.com/twosigma/bunson_kernel_sql)

### Install Groovy and Scala Together

When the sibling repositories are checked out next to this repository:

```text
workspace/
  bunson_kernel_base/
  bunson_kernel_groovy/
  bunson_kernel_scala/
  bunson_kernel_java/
```

run:

```bash
./install-all.sh lab
```

The script builds the base once, builds and installs the Groovy, Scala, Clojure,
and Java kernel distributions into one virtual environment, installs all four
kernelspecs, and starts JupyterLab.
Use `./install-all.sh console groovy` or `./install-all.sh console scala` to
start a kernel-specific Jupyter console. Use
`./install-all.sh console clojure` for Clojure, or
`./install-all.sh console java` for Java. Set
`WORKSPACE_DIR` or `VENV_DIR` to override the sibling workspace or virtualenv.
