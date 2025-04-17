#! /bin/bash

user_path=/usr/wrl
service_name=foodie
version=2.1

main_path=${user_path}/${service_name}/v${version}
project_path=${main_path}/${service_name}
project_full_name=${service_name}-${version}.jar
branch_name=v2.1

# git
echo "-------------start git pull"
cd ${project_path}
git pull origin ${branch_name}
# maven
mvn clean install -Dmaven.test.skip
echo "-------------end maven install"

# backup
cd ${main_path}
mv ${project_full_name} ${main_path}/backup/

# mv jar
cd ${project_path}/target
mv ${project_full_name} ${main_path}

echo "=========== start restart.sh ============="
cd ${project_path}/source && sh restart.sh
echo "=========== end restart.sh =============="



# 3. 覆盖前端项目
tomcat_path=${user_path}/tomcat/webapps
front_project=${project_path}/source

cd ${tomcat_path}
rm -rf foodie-center
rm -rf foodie-shop

cp -r ${front_project}/foodie-center ${tomcat_path}
cp -r ${front_project}/foodie-shop ${tomcat_path}

sed -i "s/localhost:8088/api.foodie.ateddy.cn/g" ${tomcat_path}/foodie-shop/js/common/app.js
sed -i "s/localhost:8088/api.foodie.ateddy.cn/g" ${tomcat_path}/foodie-center/js/common/app.js
sed -i "s/localhost:8080/foodie.ateddy.cn/g" ${tomcat_path}/foodie-shop/js/common/app.js
sed -i "s/localhost:8080/foodie.ateddy.cn/g" ${tomcat_path}/foodie-center/js/common/app.js
sed -i "s/localhost/foodie.ateddy.cn/g" ${tomcat_path}/foodie-shop/js/common/app.js
sed -i "s/localhost/foodie.ateddy.cn/g" ${tomcat_path}/foodie-center/js/common/app.js
cd ${user_path}/tomcat/bin && sh shutdown.sh
cd ${user_path}/tomcat/bin && sh startup.sh
echo "-------------end restart front project"