path=/usr/ateddy
jar_name=foodie-dev-api.jar
log_file_name=temp_project.log

cd ${path}

ps -ef | grep ${jar_name} | grep -v grep | grep -v '.sh' | awk '{print $2}' | xargs kill -9

nohup java -jar -Dfile.encoding="UTF-8" -Duser.timezone=GMT+08 ${jar_name}  >> ./${log_file_name} 2>&1 &

