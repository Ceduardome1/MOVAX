# MOVAX

**MOVAX** es una herramienta educativa que combina un **compilador experimental** con un **simulador de ejecución de programas**. Su propósito es permitir estudiar cómo un programa se transforma desde código fuente hasta instrucciones ejecutables y cómo se comporta durante su ejecución.

Además de mostrar las fases internas de un compilador, MOVAX permite **simular la ejecución de programas y analizar su comportamiento**, facilitando el estudio de estructuras de control, uso de memoria, flujo de instrucciones y eficiencia de algoritmos.

El proyecto está orientado principalmente a estudiantes de informática, ingeniería en sistemas y áreas relacionadas con arquitectura de computadoras y diseño de compiladores.

---

# Objetivo del Proyecto

El objetivo principal de MOVAX es proporcionar una plataforma que permita:

- Comprender el funcionamiento interno de un compilador.
- Analizar la transformación del código fuente a código ejecutable.
- Simular la ejecución de programas paso a paso.
- Visualizar el comportamiento del programa a nivel de instrucciones.
- Comparar algoritmos y estudiar su eficiencia.

La herramienta busca convertir conceptos complejos de bajo nivel en representaciones claras que faciliten el aprendizaje práctico.

---

# Funcionalidades Principales

MOVAX integra varias capacidades orientadas tanto al **análisis del proceso de compilación** como a la **simulación de ejecución de programas**.

## Análisis Léxico

El analizador léxico procesa el código fuente y lo transforma en una secuencia de tokens que representan los elementos fundamentales del lenguaje. Esta fase permite identificar palabras reservadas, operadores, identificadores y constantes.

## Análisis Sintáctico

Durante esta etapa se verifica que la secuencia de tokens cumpla con las reglas definidas por la gramática del lenguaje. El resultado es una estructura jerárquica que representa la organización del programa.

## Generación de AST

El árbol sintáctico es transformado en un **Árbol de Sintaxis Abstracta (AST)**, una representación simplificada del programa que conserva únicamente la información necesaria para las siguientes etapas del compilador.

El AST facilita el análisis semántico y la generación de código.

## Análisis Semántico

En esta fase se valida el significado del programa. Se verifican reglas relacionadas con:

- Declaración de variables
- Uso correcto de identificadores
- Compatibilidad de tipos
- Reglas semánticas del lenguaje

También se gestiona la información asociada a los símbolos del programa.

## Generación de Código Intermedio

A partir del AST se produce una representación intermedia del programa que facilita su posterior traducción a instrucciones de bajo nivel. Esta etapa permite analizar la lógica del programa de forma estructurada.

## Generación de Código Objeto

El código intermedio es traducido a instrucciones de bajo nivel orientadas a la arquitectura **x86**, permitiendo observar cómo las operaciones del lenguaje de alto nivel se convierten en instrucciones que pueden ser ejecutadas por un procesador.

---

# Simulación de Ejecución de Programas

Una de las características centrales de MOVAX es su **simulador de ejecución**.

El sistema permite ejecutar programas dentro de un entorno controlado que muestra el comportamiento del código a nivel interno. Esto facilita comprender cómo se ejecutan realmente las instrucciones dentro del sistema.

Entre los aspectos que pueden analizarse se encuentran:

- Flujo de ejecución del programa
- Uso de registros
- Cambios en memoria
- Operaciones de la pila de ejecución
- Evaluación de expresiones
- Ejecución paso a paso de instrucciones

Este enfoque permite estudiar el funcionamiento interno de los programas de forma visual y estructurada.

---

# Comparación de Algoritmos

MOVAX también tiene como objetivo permitir **comparar diferentes algoritmos y analizar su eficiencia**.

La herramienta podrá ejecutar múltiples implementaciones de un mismo problema y generar métricas relacionadas con su desempeño.

Entre los indicadores que pueden analizarse se encuentran:

- Número de instrucciones ejecutadas
- Uso de memoria
- Cantidad de operaciones realizadas
- Complejidad relativa entre algoritmos

Esto permite estudiar el comportamiento de los algoritmos más allá de la teoría, observando su impacto real durante la ejecución.

---

# Aplicaciones Educativas

MOVAX está diseñado principalmente como una herramienta de apoyo académico en áreas como:

- Diseño de compiladores
- Arquitectura de computadoras
- Programación de bajo nivel
- Análisis de algoritmos
- Estructuras de datos
- Funcionamiento interno de los programas

El proyecto busca ofrecer una forma más interactiva de estudiar conceptos que normalmente se enseñan de manera teórica.

---

# Tecnologías Utilizadas

El desarrollo de MOVAX se basa en distintas tecnologías orientadas a la implementación de compiladores y simuladores.

Entre ellas se incluyen:

- Java para la implementación del compilador y la lógica del sistema
- Estructuras de datos para representar árboles sintácticos y AST
- Arquitectura x86 para la generación de código de bajo nivel
- Git para el control de versiones del proyecto

---

# Estado del Proyecto

MOVAX se encuentra actualmente en desarrollo. El proyecto continúa evolucionando con la integración de nuevas funcionalidades relacionadas con el análisis del código, la simulación de ejecución y el estudio del comportamiento de los algoritmos.

---

# Autor

Luis Botello
Cesar Meza

Ingeniería en Sistemas

---

# Licencia

Este proyecto se distribuye con fines educativos.
