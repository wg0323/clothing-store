if redis.call('EXISTS', KEYS[1]) == 0 then
  return -1
end

local status = redis.call('HGET', KEYS[1], 'status')
local owner = redis.call('HGET', KEYS[1], 'userId')

if status == 'SCANNED' and owner == ARGV[1] then
  redis.call('HSET', KEYS[1], 'status', 'CONFIRMED')
  redis.call('PEXPIRE', KEYS[1], ARGV[2])
  return 1
end

if status == 'CONFIRMED' and owner == ARGV[1] then
  return 0
end

if status == 'SCANNED' then
  return -2
end

return -3
