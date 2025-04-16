#! /bin/bash

user_path=/usr/wrl
service_name=foodie
version=2.1

main_path=${user_path}/${service_name}/v${version}
project_path=${main_path}/${service_name}
project_full_name=${service_name}-${version}.jar
branch_name=v2.1


echo 'the service is restarting......  please check the log file'
ps -ef | grep ${service_name} | grep -v grep | grep -v '.sh' | awk '{print $2}' | xargs kill -9

cd ${main_path}
nohup java -jar -Dfile.encoding="UTF-8" -Duser.timezone=GMT+08 ${project_full_name} >> ./../start_${service_name}.log 2>&1 &

