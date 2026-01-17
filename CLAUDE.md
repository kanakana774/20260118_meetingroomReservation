# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Repository Overview

会議室予約システム - Spring Boot（Java 21 + Maven）とReact（TypeScript + Vite）で構築された、クリーンアーキテクチャに基づくフルスタックアプリケーション。

### プロジェクト構成

- **backend/**: Spring Boot REST API（Java 21、Maven）
- **frontend/**: React SPA（TypeScript、Vite）
- Docker開発環境（Claude Code実行用）

## Architecture

### クリーンアーキテクチャの層構造

バックエンドは以下の4層に分離されています。**依存の方向は常に外側から内側（Domain）に向かう**。

```
Presentation → Application → Domain ← Infrastructure
```

#### 1. Domain層 (`domain/`)
- **責務**: ビジネスロジックとルール（技術的な詳細に依存しない）
- **構成要素**:
  - `model/`: ドメインエンティティ（純粋なJavaオブジェクト、JPAアノテーションなし）
  - `repository/`: リポジトリインターフェース（ポート）
  - `service/`: ドメインサービス（複数エンティティにまたがるビジネスロジック）
  - `exception/`: ドメイン固有の例外
- **依存**: なし（他の層に依存しない）

#### 2. Application層 (`application/`)
- **責務**: ユースケースの実行フロー制御
- **構成要素**:
  - `usecase/`: ユースケース実装（1ユースケース = 1クラス）
  - `dto/`: ユースケース間のデータ転送オブジェクト
- **依存**: Domain層のみ

#### 3. Infrastructure層 (`infrastructure/`)
- **責務**: 技術的な実装詳細（DB、外部API等）
- **構成要素**:
  - `persistence/entity/`: JPAエンティティ（`@Entity`、`@Table`等のアノテーション）
  - `persistence/repository/`: リポジトリ実装（`JpaRepository`を継承）
  - `persistence/mapper/`: ドメインモデル ⇔ JPAエンティティの変換
  - `config/`: 設定クラス（DB、セキュリティ等）
- **依存**: Domain層のインターフェースを実装

#### 4. Presentation層 (`presentation/`)
- **責務**: HTTP通信とデータ変換
- **構成要素**:
  - `controller/`: RESTコントローラー（`@RestController`）
  - `dto/`: HTTPリクエスト/レスポンス用DTO
  - `exception/`: グローバル例外ハンドラー（`@RestControllerAdvice`）
- **依存**: Application層のユースケースを呼び出す

### ドメインエンティティとJPAエンティティの分離方針

**重要**: ドメインエンティティ（`domain/model/`）とJPAエンティティ（`infrastructure/persistence/entity/`）は明確に分離します。

- **ドメインエンティティ**: ビジネスルールを表現する純粋なJavaクラス（JPAアノテーションなし）
- **JPAエンティティ**: データベーステーブルとのマッピング用（`@Entity`等のアノテーション付き）
- **Mapper**: 両者の変換を行う（`infrastructure/persistence/mapper/`）

**理由**:
1. ドメインロジックがJPA実装に依存しない
2. テスタビリティの向上（ドメイン層は純粋なユニットテスト可能）
3. データベーススキーマ変更の影響範囲を局所化

### フロントエンドアーキテクチャ

- **Component-based**: 機能別にディレクトリ分割（`components/`, `pages/`）
- **Custom Hooks**: ビジネスロジックを hooks に抽出（`useRooms`, `useReservations`等）
- **Service Layer**: API通信を services に集約（`services/roomService.ts`等）
- **Type Safety**: TypeScript型定義を`models/`に集約

## Common Commands

### バックエンド（Spring Boot + Maven）

```bash
cd backend

# 依存関係のインストール（初回のみ）
mvn clean install

# アプリケーションの起動（開発モード）
mvn spring-boot:run

# アプリケーションの起動（プロファイル指定）
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# ビルド（JARファイル生成）
mvn clean package

# ビルドしたJARの実行
java -jar target/meeting-room-reservation-0.0.1-SNAPSHOT.jar

# テスト実行
mvn test

# 特定のテストクラスのみ実行
mvn test -Dtest=ReservationUseCaseTest

# 特定のテストメソッドのみ実行
mvn test -Dtest=ReservationUseCaseTest#shouldCreateReservationSuccessfully

# コードフォーマット確認（Spotless使用時）
mvn spotless:check

# コードフォーマット適用
mvn spotless:apply

# データベースマイグレーション（Flyway）
mvn flyway:migrate

# マイグレーション情報確認
mvn flyway:info
```

### フロントエンド（React + Vite）

```bash
cd frontend

# 依存関係のインストール
npm install

# 開発サーバー起動（ホットリロード有効）
npm run dev

# 本番ビルド
npm run build

# 本番ビルドのプレビュー
npm run preview

# リンター実行（ESLint）
npm run lint

# リンター自動修正
npm run lint:fix

# 型チェック
npm run type-check

# テスト実行（Vitest使用時）
npm test

# テスト（ウォッチモード）
npm test -- --watch
```

### Docker環境

```bash
# コンテナのビルドと起動
docker-compose up -d

# コンテナの停止
docker-compose down

# コンテナの再ビルド
docker-compose up -d --build

# コンテナシェルにアクセス
docker exec -it claude-dev-container bash

# コンテナログ確認
docker logs claude-dev-container

# Claude Code実行
docker exec -it claude-dev-container claude-code
```

## Environment Setup

### バックエンド

`backend/src/main/resources/application.yml`または環境変数で以下を設定:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/meetingroom
    username: your_username
    password: your_password
  jpa:
    hibernate:
      ddl-auto: validate  # 本番環境では必ずvalidate
    show-sql: true        # 開発環境のみtrue
```

### フロントエンド

`frontend/.env.local`を作成（Gitにコミットしない）:

```
VITE_API_BASE_URL=http://localhost:8080/api
```

### Docker環境

`.env` ファイルに `ANTHROPIC_API_KEY` を設定（docker-compose.yml:11で自動読み込み）。

## Coding Conventions

### バックエンド（Java）

#### 命名規則

- **クラス名**: PascalCase（例: `CreateReservationUseCase`）
- **メソッド名**: camelCase（例: `findAvailableRooms()`）
- **定数**: UPPER_SNAKE_CASE（例: `MAX_RESERVATION_DAYS`）
- **パッケージ名**: 小文字のみ（例: `com.example.meetingroom.domain.model`）

#### レイヤー間の依存ルール

**絶対に守るべきルール**:

1. **Domain層は他の層に依存しない**
   - `domain/model/` には JPA アノテーション（`@Entity`, `@Column`等）を付けない
   - Spring のアノテーション（`@Service`, `@Component`等）も使用しない
   - 純粋な Java クラスとして実装

2. **依存の方向**
   ```
   Presentation → Application → Domain ← Infrastructure
   ```
   - Presentation は Application を呼び出す
   - Application は Domain を呼び出す
   - Infrastructure は Domain のインターフェースを実装
   - **逆方向の依存は禁止**（例: Domain → Infrastructure は NG）

3. **Repository の実装**
   - インターフェース: `domain/repository/MeetingRoomRepository.java`
   - 実装クラス: `infrastructure/persistence/repository/MeetingRoomRepositoryImpl.java`
   - 実装クラスは `@Repository` を付与し、Domain のインターフェースを implements

#### DTOとEntity変換

- **Presentation層**: `PresentationDTO ↔ ApplicationDTO`
- **Application層**: `ApplicationDTO ↔ DomainModel`
- **Infrastructure層**: `DomainModel ↔ JpaEntity`

各層で専用のMapperまたは変換メソッドを用意。

#### テスト

- **ドメインロジック**: 純粋なユニットテスト（Mockitoなど使わない）
- **ユースケース**: Mockitoでリポジトリをモック
- **リポジトリ実装**: `@DataJpaTest` で統合テスト
- **コントローラー**: `@WebMvcTest` + MockMvc

#### アノテーション使用方針

- **Domain層**: アノテーション不使用（Lombok の `@Getter`, `@Builder` のみ許可）
- **Application層**: `@Service`, `@Transactional`
- **Infrastructure層**: `@Repository`, `@Entity`, `@Table` 等
- **Presentation層**: `@RestController`, `@RequestMapping`, `@Valid` 等

### フロントエンド（TypeScript + React）

#### 命名規則

- **コンポーネント**: PascalCase（例: `ReservationForm.tsx`）
- **関数/変数**: camelCase（例: `handleSubmit`, `isLoading`）
- **型/インターフェース**: PascalCase（例: `type Room`, `interface Reservation`）
- **カスタムフック**: `use` プレフィックス（例: `useRooms`）
- **定数**: UPPER_SNAKE_CASE（例: `API_BASE_URL`）

#### コンポーネント設計

- **関数コンポーネント**のみ使用（クラスコンポーネント禁止）
- **1ファイル1コンポーネント**原則
- Props は interface で定義

```typescript
interface ReservationFormProps {
  roomId: string;
  onSubmit: (data: ReservationData) => void;
}

export const ReservationForm: React.FC<ReservationFormProps> = ({ roomId, onSubmit }) => {
  // ...
}
```

#### 状態管理

- **ローカル状態**: `useState`
- **副作用**: `useEffect`
- **複雑な状態**: カスタムフック（`hooks/`）に抽出
- **グローバル状態**: Context API または Zustand（必要に応じて）

#### API通信

- API 呼び出しは必ず `services/` に集約
- コンポーネントから直接 axios を呼ばない

```typescript
// services/reservationService.ts
export const createReservation = async (data: CreateReservationRequest) => {
  const response = await api.post('/reservations', data);
  return response.data;
};

// コンポーネント内
const handleSubmit = async (data) => {
  await createReservation(data);
};
```

#### 型安全性

- `any` 型の使用禁止（やむを得ない場合のみ `unknown` を使用）
- API レスポンスは必ず型定義
- `models/` で型を集中管理

## Development Workflow

### 新機能追加の流れ

1. **Domain層**: エンティティ、リポジトリインターフェース、ドメインサービスを定義
2. **Application層**: ユースケースを実装
3. **Infrastructure層**: リポジトリ実装、JPAエンティティ、Mapperを作成
4. **Presentation層**: コントローラーとDTO を作成
5. **Frontend**: API Service → Custom Hook → Component の順で実装
6. **Test**: 各層のテストを作成

### データベースマイグレーション

Flyway を使用。マイグレーションファイルは `backend/src/main/resources/db/migration/` に配置。

- 命名規則: `V{バージョン}__{説明}.sql`（例: `V1__create_users_table.sql`）
- マイグレーションは**追加のみ**（既存ファイルの変更禁止）
- ロールバックが必要な場合は新しいマイグレーションで対応

## Notes

### Docker環境

- コンテナ内の `/app` ディレクトリはホストとボリュームマウント（docker-compose.yml:7）
- `tty: true` と `stdin_open: true` で対話型セッションをサポート（docker-compose.yml:13-14）
- Git と procps がインストール済み（Dockerfile:8-10）
- 作業ディレクトリは常に `/app`（Dockerfile:14）

### Java 21 の使用

- **Virtual Threads**: 高負荷処理で活用可能
- **Record Classes**: DTO に積極的に使用
- **Pattern Matching**: switch 文で使用可能
- **Sealed Classes**: ドメインモデルの制約表現に使用
