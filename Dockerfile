# ==========================================
# 1. ベースOSの選択
# ==========================================
# Claude CodeがNode.js製のツールであるため、Node.js 20が入った軽量Linux(Debian)をベースにします。
FROM node:20-slim

# ==========================================
# 2. 基本ツールとJava 21, Mavenのインストール
# ==========================================
# 複数のRUN命令を分けるとイメージが重くなるため、&& で繋いで一気に実行します。
RUN apt-get update && apt-get install -y \
    git \
    procps \
    wget \
    gnupg \
    apt-transport-https \
    ca-certificates \
    && mkdir -p /etc/apt/keyrings \
    # --- Adoptium (Javaの配布元) の公式GPGキー(印鑑)を取得 ---
    # これにより、ダウンロードするJavaが改ざんされていないか確認可能になります。
    && wget -O - https://packages.adoptium.net/artifactory/api/gpg/key/public | gpg --dearmor > /usr/share/keyrings/adoptium.gpg \
    # --- Adoptiumリポジトリ(入手先住所)を目録に追加 ---
    && echo "deb [signed-by=/usr/share/keyrings/adoptium.gpg] https://packages.adoptium.net/artifactory/deb bookworm main" > /etc/apt/sources.list.d/adoptium.list \
    # --- Java 21 と Maven のインストール ---
    && apt-get update && apt-get install -y \
    temurin-21-jdk \
    maven \
    # --- 後片付け ---
    # インストールに使った一時ファイルを消して、コンテナのサイズを小さく保ちます。
    && rm -rf /var/lib/apt/lists/*

# ==========================================
# 3. コンテナ内の作業場所の設定
# ==========================================
# 以降のコマンドが実行されるディレクトリを指定。（なければ作成される）
WORKDIR /app

# ==========================================
# 4. Claude Codeのインストール
# ==========================================
# npmを使って、anthropic公式のAI開発ツール「Claude Code」をグローバルにインストール。
RUN npm install -g @anthropic-ai/claude-code


# 【追加】作業ディレクトリの所有権を node ユーザーに変更
RUN mkdir -p /app && chown node:node /app

# 【追加】Gitの安全設定を node ユーザーに対しても行う
RUN git config --global --add safe.directory /app

# ==========================================
# 5. 環境変数の設定
# ==========================================
# JavaやMavenが「Javaの場所」を特定できるようにパスを通します。
# amd64版を想定していますが、構成に合わせて指定。
ENV JAVA_HOME=/usr/lib/jvm/temurin-21-jdk-amd64
ENV PATH="${JAVA_HOME}/bin:${PATH}"

# 【追加】ここから下の実行ユーザーを root から node に切り替える
USER node

# ==========================================
# 6. コンテナ維持の設定
# ==========================================
# コンテナは「実行するプロセス」がなくなると終了してしまいます。
# tail -f /dev/null を実行し続けることで、コンテナを起動したままにします。
CMD ["tail", "-f", "/dev/null"]