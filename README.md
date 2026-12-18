# SubDroid

Launcher Android (Kotlin) para selecionar a instalação de PC do Subnautica, analisar os arquivos e tentar executá-la por uma camada de compatibilidade Windows.

## O que está implementado
- Interface nativa com tema azul-marinho e ciano, em português.
- Seleção da pasta do jogo via Storage Access Framework, com permissão persistente.
- Análise da pasta: arquivos encontrados/ausentes, estrutura, tamanho.
- Validação antes de iniciar, com mensagens de erro reais.
- Armazenamento de configurações (resolução, FPS, qualidade) em SharedPreferences.
- Contrato `CompatibilityLayer` para integrar uma camada real.

## O que ainda NÃO está implementado
- Camada de compatibilidade Windows (Wine/Box64): precisa ser integrada como componente externo e validada com Unity. Até lá, INICIAR JOGO informa que a execução não pode ser garantida.
- Controles touchscreen, sistema de idiomas, gerenciador de arquivos com backup: telas exibem "em desenvolvimento".
- Aplicação real das configurações gráficas (dependem da camada).
- Versão do jogo: não é lida nesta etapa.

## Requisitos do jogo
Você precisa ter sua própria cópia legítima do Subnautica para PC. Este projeto não inclui nem distribui arquivos do jogo, não converte EXE e não contorna proteções.

## Compilar pelo GitHub
1. Envie a pasta `SubDroid` para um repositório.
2. Abra a aba **Actions** e execute o workflow **Build SubDroid APK** (ou faça um push).
3. Ao terminar, baixe o artifact **SubDroid-debug**.

## Compilar localmente
Com JDK 17, Android SDK e Gradle 8.7 instalados:
```
gradle assembleDebug
```
O APK fica em `app/build/outputs/apk/debug/`.

## Observação sobre o Gradle Wrapper
O arquivo `gradle-wrapper.properties` está incluído, mas o binário `gradle-wrapper.jar` não pôde ser gerado neste ambiente. O workflow usa o Gradle instalado pelo `setup-gradle`. Para gerar o wrapper completo localmente, execute `gradle wrapper --gradle-version 8.7`.

## Licença
MIT (ver LICENSE).
