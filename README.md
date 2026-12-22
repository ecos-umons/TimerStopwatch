[![Release](https://img.shields.io/github/v/release/sgl-umons/TimerStopwatch?label=Latest%20Release)](https://github.com/sgl-umons/TimerStopwatch/releases/latest)
[![Java](https://img.shields.io/badge/dynamic/xml?url=https%3A%2F%2Fraw.githubusercontent.com%2Fsgl-umons%2FTimerStopwatch%2Fmain%2Fpom.xml&query=%2F%2F*%5Blocal-name()%3D'java.version'%5D&label=Java&logo=openjdk&color=blue)](pom.xml)
[![JUnit](https://img.shields.io/badge/dynamic/xml?url=https%3A%2F%2Fraw.githubusercontent.com%2Fsgl-umons%2FTimerStopwatch%2Fmain%2Fpom.xml&query=%2F%2F*%5Blocal-name()%3D'junit.version'%5D&label=JUnit&logo=junit5&color=green)](pom.xml)
![Maven Build](https://github.com/sgl-umons/TimerStopwatch/actions/workflows/maven.yml/badge.svg)
![CodeQL](https://github.com/sgl-umons/TimerStopwatch/actions/workflows/codeql.yml/badge.svg)
![PMD](https://github.com/sgl-umons/TimerStopwatch/actions/workflows/pmd.yml/badge.svg)
[![OpenSSF Scorecard](https://api.securityscorecards.dev/projects/github.com/sgl-umons/TimerStopwatch/badge)](https://securityscorecards.dev/viewer/?uri=github.com/sgl-umons/TimerStopwatch)
[![SWH](https://archive.softwareheritage.org/badge/origin/https://github.com/sgl-umons/TimerStopwatch/)](https://archive.softwareheritage.org/browse/origin/?origin_url=https://github.com/sgl-umons/TimerStopwatch)

# TimerStopwatch
Java implementation of a statechart with Timer and Stopwatch functionality.
This repository contains a simple example used for teaching purposes by Tom Mens at the University of Mons.
The example is an event-based application for a timer and stopwatch. It can be controlled through 3 buttons that trigger events.
The example is documented with UML class diagrams and a statechart model.

The aim of the example is to illustrate how to model a hierarchical statechart with history states, 
how to implement this model in Java in object-oriented style using the State Design Pattern,
and how to test it with JUnit unit tests.


### Video Tutorial
See https://www.youtube.com/watch?v=5uYOPUj5J3Q
for a tutorial on YouTube that explains an older variant of this example.

### Prerequisites

* You need a running version of Java (see the badge above for the required version) in order to compile, test and execute the code.
* You also need Maven, since this project is accompanied by a pom.xml file to install (i.e., compile, test, package and run) the application. 

### Installation instructions

The code can be compiled, tested and executed with maven:

- `mvn clean` removes all generated files (the `target` directory) to be able to produce a clean build
- `mvn compile` compiles the source code
- `mvn test` compiles and runs the unit tests
- `mvn package` compiles, tests and creates a jar file
- `mvn test-compile pmd:check` checks the quality of the main and test code with [PMD](https://pmd.github.io/), using the rules in `pmd-ruleset.xml`

### Execution instructions

- `mvn exec:java` executes the compiled code with its GUI (same as `mvn exec:java -Dexec.args=--gui`)
- `mvn exec:java -Dexec.args=--console` executes the compiled code with a console interface in the terminal (type `h` for help)

The console interface reads one command per line, so it can also run a scenario of commands stored in a file.
For example, to run the example scenario used by the tests:
```
mvn -q compile exec:java -Dexec.args=--console < src/test/resources/console/session-input.txt
```
The expected output of this scenario is in `src/test/resources/console/session-expected.txt`, where `<BELL>` denotes the bell that rings when the timer reaches 0.

## Built With

*  [Maven](https://maven.apache.org/) - an open source build automation and dependency management tool
*  [JUnit](https://junit.org/) - a unit testing framework for Java

## License

Source code distributed under [Apache-2.0](https://www.apache.org/licenses/LICENSE-2.0) license.

## Acknowledgments

* Software Engineering Lab, Faculty of Sciences, University of Mons, Belgium.
