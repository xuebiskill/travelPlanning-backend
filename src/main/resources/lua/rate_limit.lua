-- 固定窗口限流：计数 +1，首次计数时设置过期时间
-- KEYS[1] : 限流的 key，例如 rate:login:ip:127.0.0.1
-- ARGV[1] : 窗口长度（秒）
-- 返回    : 当前窗口内的累计次数

local c = redis.call('INCR', KEYS[1])

if c == 1 then
    redis.call('EXPIRE', KEYS[1], ARGV[1])
end

return c