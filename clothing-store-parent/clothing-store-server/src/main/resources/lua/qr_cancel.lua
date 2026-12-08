if redis.call('EXISTS', KEYS[1]) == 0 then
  return -1
end

local status = redis.call('HGET', KEYS[1], 'status')
local owner = redis.call('HGET', KEYS[1], 'userId')

if status ~= 'SCANNED' then
  return -3
end

if owner ~= ARGV[1] then
  return -2
end

redis.call('HSET', KEYS[1], 'status', 'CANCELED')
return 1
