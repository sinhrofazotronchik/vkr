migrate 


select 'insert into accounts(login,email) values ('''|| REPLACE(u.email,'@lanit.ru','') || ''','''|| u.email || ''');
insert into wireguard_peer(account_id,config_id,private_key,public_key,preshare_key,ip ) values ((select id from accounts where email=''' || u.email ||'''),''1'', '''|| u.private_key ||''', '''|| u.public_key  ||''', '''|| u.preshared_key  ||''', '''|| u.ips_str  ||''');
' from peers  u ;



mc alias set myminio http://localhost:9000 minio-root-user minio-root-password
mc anonymous set download myminio/inventory-photos/temp