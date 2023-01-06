ps -ef | grep foodie-dev-api | grep -v grep | awk '{print $2}' | xargs kill -9
cd /usr/alone
nohup java  -Xmx512m -Xms128m -jar -Dfile.encoding="UTF-8" -Duser.timezone=GMT+08 -XX:+PrintGCTimeStamps -verbosegc -XX:+PrintGCDetails -XX:+PrintGCDateStamps -Xloggc:logs/jvm.log /usr/alone/foodie-dev-api.jar  >> ./start_history.log 2>&1 &
