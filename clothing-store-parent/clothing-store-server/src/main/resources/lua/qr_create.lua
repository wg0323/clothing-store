redis.call('HSET', KEYS[1],
  'status', 'WAITING',
  'secretHash', ARGV[1],
  'webAgent', ARGV[2],
  'webIp', ARGV[3])
redis.call('PEXPIRE', KEYS[1], ARGV[4])
return 1
