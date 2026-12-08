if redis.call('EXISTS', KEYS[1]) == 0 then
  return -1
end

local status = redis.call('HGET', KEYS[1], 'status')
local owner = redis.call('HGET', KEYS[1], 'userId')

if status == 'WAITING' then
  redis.call('HSET', KEYS[1],
    'status', 'SCANNED',
    'userId', ARGV[1],
    'device', ARGV[2],
    'scanIp', ARGV[3])
  return 1
end

if status == 'SCANNED' then
  if owner == ARGV[1] then
    return 0
  end
  return -2
end

return -3
