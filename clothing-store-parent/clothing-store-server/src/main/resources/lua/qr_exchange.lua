if redis.call('EXISTS', KEYS[1]) == 0 then
  return '-1'
end

if redis.call('HGET', KEYS[1], 'status') ~= 'CONFIRMED' then
  return '-3'
end

if redis.call('HGET', KEYS[1], 'secretHash') ~= ARGV[1] then
  return '-4'
end

local userId = redis.call('HGET', KEYS[1], 'userId')
redis.call('DEL', KEYS[1])
return userId
