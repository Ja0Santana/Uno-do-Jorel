# Uno do Jorel

Um jogo digital de cartas inspirado no tradicional jogo de cartas Uno, personalizado com a tematica e personagens do desenho Irmao do Jorel. O projeto foi desenvolvido em Java utilizando o framework JavaFX para a interface grafica.

## Tecnologias Utilizadas

- Java 21
- JavaFX 21
- jpackage (para empacotamento do executavel nativo no Windows)

## Funcionalidades e Regras Especiais

O jogo implementa as regras classicas do Uno, acrescidas de cartas especiais baseadas na tematica da serie animada:
- **Birra do Jorel**: Faz com que o jogador seguinte compre cartas adicionais da pilha.
- **Troca de Mao**: Permite que o jogador atual troque a sua mao de cartas com a mao de outro jogador.
- **Fuca**: Oculta as cartas dos jogadores adversarios do chat de logs para manter o segredo estrategico.
- **Chat de Logs**: Registro detalhado e em tempo real de todos os eventos da partida (compras, descartes, acoes especiais e vitorias).

## Estrutura do Projeto

- `src/`: Codigo-fonte do jogo dividido em pacotes Controller, Models, Infrastructure, View e Service.
- `resources/`: Recursos visuais e assets de imagem da interface do jogo.
- `baralho`: Arquivo de configuracao contendo o layout e as definicoes do baralho de cartas do jogo.

## Como Executar

### Requisitos
- Java JDK 21 instalado e configurado nas variaveis de ambiente.
- JavaFX SDK 21 configurado no classpath/module-path.

### Execucao via Linha de Comando (JAR)
Para rodar a aplicacao compilada a partir do terminal de dentro da pasta `out/artifacts/UnoDoJorel_jar/`:
```bash
java --module-path "/caminho/para/javafx-sdk-21/lib" --add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.swing,javafx.media,javafx.web -jar UnoDoJorel.jar
```

### Execucao via Executavel Nativo
O executavel nativo para Windows se encontra empacotado sob a pasta de distribuicao. Nao ha necessidade de instalar o Java ou dependencias adicionais.
Basta acessar o diretorio `out/artifacts/UnoDoJorel_jar/UnoDoJorel/` e executar o arquivo:
```
UnoDoJorel.exe
```

## Versionamento e Distribuicao

O build e empacotamento nativo do Windows foi gerado utilizando o utilitario `jpackage`, integrando o runtime JavaFX modular de forma nativa na JVM embarcada na pasta de distribuicao.
