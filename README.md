# Againly (challenge-up-ru)

Трекер коротких челленджей и привычек для Android. Jetpack Compose + Room + WorkManager + AlarmManager.

## Сборка

Локально: положи `app/impulse.jks` и задай переменные окружения
`KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` — иначе release-сборка упадёт с понятной ошибкой.
Для debug-сборки без подписи достаточно убрать/переименовать `app/impulse.jks`.

CI (GitHub Actions): ключ хранится в секретах репозитория,
`keystore.b64` и `*.jks` в репозиторий больше не попадают (см. `.gitignore`).

### Настройка секретов CI

1. `Settings → Secrets and variables → Actions → New repository secret`
2. Добавь:
   - `KEYSTORE_B64` — `base64 -w0 impulse.jks`
   - `KEYSTORE_PASSWORD` — пароль хранилища
   - `KEY_ALIAS` — alias ключа (например, `impulse`)
   - `KEY_PASSWORD` — пароль ключа

⚠️ Прежний ключ был опубликован в репозитории — если репозиторий публичный,
считай ключ скомпрометированным. Для обновлений уже установленных APK нужна
та же подпись: либо сгенерируй новый ключ (потребует переустановки),
либо сохрани старый `impulse.jks` локально и в секреты CI, а из истории
репозитория ключ убери.
