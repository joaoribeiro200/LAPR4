# Project Shodrone

## 1. Description of the Project

Shodrone is a software project aimed at managing and coordinating drone operations. It provides functionalities for mission planning, monitoring, and execution, ensuring efficiency and safety in drone operations.

## 2. Planning and Technical Documentation

All planning and technical documentation can be found in the [docs](docs/) folder.

## 3. How to Build

To build the project, ensure you have Java and Maven installed. Then, run the following command:

```sh
./build-all.sh
```

For Windows users:

```bat
./build-all.bat
```

## 4. How to Execute Tests

To execute tests, run the following command:

```sh
mvn test
```

Or use the quick build script:

```sh
./quickbuild.sh
```

## 5. How to Run

To run the application, execute the main class from the respective module using Maven:

```sh
./run.bat
```

## 6. How to Install/Deploy into Another Machine (or Virtual Machine)

1. Ensure Java and Maven are installed.
2. Clone the repository:

   ```sh
   git clone https://github.com/Departamento-de-Engenharia-Informatica/sem4pi-2024-2025-sem4pi_2024_2025_g22.git
   ```

3. Navigate to the project folder:

   ```sh
   cd shodrone
   ```

4. Build the project:

   ```sh
   ./build-all.sh
   ```

5. Run the application as described in section 5.

## 7. How to Generate PlantUML Diagrams

To generate PlantUML diagrams for documentation, execute the script (for Linux/Unix/macOS):

```sh
./generate-plantuml-diagrams.sh
```

Ensure that the `libs/plantuml-1.2023.1.jar` file is present in the `libs` folder before executing the script.

## 8. Team Members

The development of **Shodrone** was carried out by the following team members:

| Name          | Student Number |
|---------------|----------------|
| Rodrigo Faria | 1231196        |
| João Pedro    | 1230669        |
| João Miguel   | 1230707        |
| Tiago Botelho | 1211720        |
| Rui Félix     | 1230519        |

---

## 9. License

This project is licensed under the **MIT License**. See the full license below:
MIT License

Copyright (c) 2025 Team Intercontinental

Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files (the "Software"), to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
