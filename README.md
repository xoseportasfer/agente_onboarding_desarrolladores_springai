# Spring AI Multiagente - Onboarding de Desarrolladores

Proyecto de referencia en Java/Spring AI que adapta un flujo tipo LangGraph con agentes especializados:

- `mapeador_de_estructura`
- `analista_de_puntos_entrada`
- `redactor_guia_bienvenida`
- `manager` (orquestador)

## Requisitos

- Java 17+
- Maven 3.9+
- Ollama instalado y corriendo localmente
- Modelo disponible en Ollama, por ejemplo:

```bash
ollama pull mistral
```

## Ejecutar

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="https://github.com/xoseportasfer/xestor_reputacion_dixital"
```

Si no pasas argumento, se usa una URL por defecto.

## Estructura principal

- `com.onboarding.springai.agents`: clases independientes por agente.
- `com.onboarding.springai.tools.RepoExplorationTool`: tool de clonacion/exploracion.
- `com.onboarding.springai.workflow.OnboardingWorkflowRunner`: ciclo de ejecucion y transiciones.
- `com.onboarding.springai.state`: estado compartido entre agentes.

## Notas

- El flujo replica la secuencia del ejemplo original:
  1. Estructura del proyecto
  2. Analisis de entry points
  3. Redaccion de guia de bienvenida
- La herramienta `clone_and_explore_repo` usa `git clone --depth 1` en un directorio temporal y lo elimina al finalizar.
