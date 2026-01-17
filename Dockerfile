# 1. ベースとなるOS（Node.jsが入った軽量版Linux）
FROM node:20-slim

# 2. Claude Codeが動作するために必要なツール（Gitなど）をインストール
# - apt-get update: パッケージリストの更新
# - git: Claude Codeが差分を管理するのに必須
# - procps: プロセス管理用
RUN apt-get update && apt-get install -y \
    git \
    procps \
    && rm -rf /var/lib/apt/lists/*

# 3. コンテナ内の作業ディレクトリを /app に設定
WORKDIR /app

# 4. Claude Codeをグローバルにインストール
RUN npm install -g @anthropic-ai/claude-code

# 5. (重要) コンテナが起動したままになるように設定
CMD ["tail", "-f", "/dev/null"]
