# NEXUS SUPER AI 2.0 — Android starter

Este projeto é um aplicativo Android independente inspirado no conceito NEXUS. **Não é uma versão modificada do aplicativo oficial Gemini** e não inclui nem substitui código proprietário do Google.

## Gerar APK no GitHub
1. Crie um repositório novo no GitHub.
2. Envie todos os arquivos desta pasta para a raiz do repositório.
3. Abra **Actions** e execute **Build NEXUS SUPER AI APK** (ou faça push para `main`).
4. Baixe o artefato `NEXUS-SUPER-AI-2.0-debug` na execução concluída.

O workflow gera um APK de depuração para testes. Para distribuição pública, configure uma assinatura de release própria e proteja o keystore e as senhas como GitHub Secrets.

## Conector de modelo
O app permite inserir uma chave Gemini API na tela. A chave é mantida somente na memória enquanto a tela está aberta e não é salva no código-fonte. Não distribua o APK com uma chave pessoal. Para uso em produção, substitua chamadas diretas por um backend seu que controle autenticação, quotas e segredos.

A disponibilidade do modelo depende da API, da região, da conta e das condições atuais do serviço.

## Limitações atuais
- É uma base funcional inicial, não um agente autônomo completo.
- Não executa automaticamente código HTML nem modifica APKs de terceiros.
- Não contém acesso privilegiado ao aplicativo Gemini original.
- A resposta depende de conexão e de acesso válido à API.
- Faça testes e revise as dependências antes de distribuir.

## Requisitos
Android Studio/Gradle compatível com Android Gradle Plugin 8.7.3 e JDK 17. O GitHub Actions instala JDK 17 e Gradle.
