local userId = redis.call('HGET', KEYS[1], 'userId')
local clientType = redis.call('HGET', KEYS[1], 'clientType')
if not userId then
  return nil
end
redis.call('DEL', KEYS[1])
return userId .. '|' .. clientType
