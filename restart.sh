#! /bin/bash

path=/usr/ateddy
project_path=${path}/foodie

# 1. 拉取最新代码
echo "-------------start git pull"
cd ${project_path}
git pull
# maven
mvn clean install -Dmaven.test.skip
echo "-------------end maven install"

# 2. 重启后端项目
jar_name=foodie-dev-api.jar
log_file_name=temp_project.log
cd ${path}
ps -ef | grep ${jar_name} | grep -v grep | grep -v '.sh' | awk '{print $2}' | xargs kill -9
nohup java -jar -Dfile.encoding="UTF-8" -Duser.timezone=GMT+08 ${jar_name}  >> ./${log_file_name} 2>&1 &
echo "-------------end restart backend project"

# 3. 覆盖前端项目
tomcat_path=${path}/tomcat/webapp
front_project=${project_path}/source

cd ${tomcat_path}
rm -rf foodie-center
rm -rf foodie-shop

cp -r ${front_project}/foodie-center ${tomcat_path}
cp -r ${front_project}/foodie-shop ${tomcat_path}
echo "-------------end restart front project"