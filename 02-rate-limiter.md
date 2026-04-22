# Задача 2: Rate Limiter

## Контекст

Вы разрабатываете API Gateway для высоконагруженного сервиса. Необходимо реализовать Rate Limiter, который ограничивает количество запросов от каждого клиента за определённый временной интервал.

## Бизнес-требования

Реализовать компонент ограничения частоты запросов, который:

1. Принимает идентификатор клиента и решает — пропустить запрос или отклонить
2. Поддерживает разные стратегии лимитирования
3. Поддерживает конфигурацию лимитов per-client

## Определения

### Стратегии лимитирования

| Стратегия        | Описание                                                                 |
| ---------------- | ------------------------------------------------------------------------ |
| Fixed Window     | Фиксированное окно (например, 100 запросов в минуту, окно — с :00 по :59) |
| Sliding Window   | Скользящее окно (последние N секунд от текущего момента)                 |
| Token Bucket     | Корзина токенов: токены добавляются с постоянной скоростью, запрос "тратит" токен |

### Конфигурация клиента

| Поле         | Описание                                      |
| ------------ | --------------------------------------------- |
| `clientId`   | Уникальный идентификатор клиента              |
| `maxRequests`| Максимальное количество запросов за период     |
| `windowMs`   | Длина временного окна в миллисекундах          |
| `tier`       | Уровень клиента (FREE, STANDARD, PREMIUM)      |

## Задача

```java
interface RateLimiter {

    /**
     * Проверить, разрешён ли запрос для данного клиента.
     *
     * @param clientId идентификатор клиента
     * @return результат проверки
     */
    RateLimitResult tryAcquire(String clientId);
}

record RateLimitResult(
    boolean allowed,
    int remainingRequests,
    long retryAfterMs  // через сколько мс можно повторить, если отклонён
) {}

class SlidingWindowRateLimiter implements RateLimiter {

    public SlidingWindowRateLimiter(RateLimitConfig config) {
        // место для кода
    }

    @Override
    public RateLimitResult tryAcquire(String clientId) {
        // место для кода
    }
}
```

## Ограничения

- Потокобезопасность: лимитер будет вызываться из нескольких потоков одновременно
- Память: нельзя хранить каждый запрос вечно, нужна стратегия очистки
- Точность: допускается погрешность ±1% для sliding window
- Латентность: операция `tryAcquire` должна работать за O(1) или O(log n)

## Примеры

### Пример 1: Sliding Window, лимит 5 req/10s

```
t=0s   tryAcquire("user1") → allowed=true,  remaining=4
t=2s   tryAcquire("user1") → allowed=true,  remaining=3
t=4s   tryAcquire("user1") → allowed=true,  remaining=2
t=6s   tryAcquire("user1") → allowed=true,  remaining=1
t=8s   tryAcquire("user1") → allowed=true,  remaining=0
t=9s   tryAcquire("user1") → allowed=false, retryAfterMs=1000
t=11s  tryAcquire("user1") → allowed=true,  remaining=0  (запрос t=0 вышел из окна)
```

### Пример 2: Token Bucket, rate=2/sec, burst=5

```
// Начальное состояние: 5 токенов (burst)
t=0s   tryAcquire("user1") → allowed=true,  remaining=4
t=0s   tryAcquire("user1") → allowed=true,  remaining=3
t=0s   tryAcquire("user1") → allowed=true,  remaining=2
t=0s   tryAcquire("user1") → allowed=true,  remaining=1
t=0s   tryAcquire("user1") → allowed=true,  remaining=0
t=0s   tryAcquire("user1") → allowed=false, retryAfterMs=500
t=1s   tryAcquire("user1") → allowed=true,  remaining=1  (за 1s добавилось 2 токена)
```

## Болванки классов

```java
record RateLimitConfig(
    int maxRequests,
    long windowMs
) {}

// Для разных тиров
enum ClientTier {
    FREE(60, 60_000),        // 60 req/min
    STANDARD(600, 60_000),   // 600 req/min
    PREMIUM(6000, 60_000);   // 6000 req/min

    final int maxRequests;
    final long windowMs;

    ClientTier(int maxRequests, long windowMs) {
        this.maxRequests = maxRequests;
        this.windowMs = windowMs;
    }
}
```

---

## Фоллоуапы

### Фоллоуап 1: Распределённый Rate Limiter
Сервис запущен на 10 инстансах за балансером. Как обеспечить единый лимит? Redis? Gossip protocol?

### Фоллоуап 2: Graceful degradation
При недоступности хранилища (Redis упал) — что делать? Пропускать всех? Блокировать? Local fallback?

### Фоллоуап 3: Динамические лимиты
Лимиты меняются в рантайме (акция — увеличиваем лимит). Как применить без потери текущих счётчиков?

### Фоллоуап 4: Приоритизация
Внутри лимита у клиента есть "важные" и "обычные" запросы. Важные не должны отклоняться, пока не исчерпан весь лимит.

---

## Критерии оценки

| Критерий             | Что смотрим                                                    |
| -------------------- | -------------------------------------------------------------- |
| Потокобезопасность   | ConcurrentHashMap, атомарные операции, отсутствие race conditions |
| Алгоритмы            | Правильная реализация выбранной стратегии                      |
| Управление памятью   | Очистка устаревших данных, отсутствие утечек                   |
| API дизайн           | Информативность ответа, удобство использования                 |
| Тестируемость        | Инъекция времени (Clock), детерминированные тесты              |
