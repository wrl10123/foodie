var index = new Vue({
    el: "#shopcart",
    data: {
        userIsLogin: false,
        userInfo: {},

        keywords: null,

        shopcartList: [],
        specIds: [],	// 选中的那些商品规格
        allChecked: false,	// chkbox是否全部选中

        allSelectedCounts: 0,	// 购物车中选则的几项
        totalAmount: 0,			// 购物车中选则的几项商品总价
    },
    created() {
        // var me = this;
        // 通过cookie判断用户是否登录
        this.judgeUserLoginStatus();

        // 从购物车中拿到商品的数量
        this.shopcartItemCounts = app.getShopcartItemCounts();

        // 渲染购物车商品数据到页面
        this.renderShopcart();
    },
    watch: { //深度 watcher
        'specIds': {
            handler: function(val, oldVal) {
                if (val.length === this.shopcartList.length) {
                    this.allChecked = true;
                } else {
                    this.allChecked = false;
                }
                this.reCalItemsCountsAndAmount();
            },
            deep: true
        }
    },
    methods: {
        goUserCenter() {
        // 判断用户是否登录
        var userIsLogin = this.userIsLogin;
        if (!userIsLogin) {
            // 用户未登录，则跳转
            window.location.href = "login.html?returnUrl=" + app.centerServerUrl;
        } else {
            window.location.href = app.centerServerUrl;
        }
    },
        // 前往结算页面
        goPay() {
            var shopcartList = app.getShopcartList();
            if (shopcartList.length <= 0) {
                alert("购物车中没有商品，无法结算");
                return;
            }

            var selectedItemSpecIds = this.specIds;
            if (selectedItemSpecIds.length <= 0) {
                alert("请至少在购物车中选择一个商品后再结算");
                return;
            }

            // 判断是否登录
            var userIsLogin = this.userIsLogin;
            if (userIsLogin) {
                var specIdsStr = selectedItemSpecIds.toString();
                window.location.href = "pay.html?selectedItemSpecIds=" + specIdsStr;
            } else {
                var bool = window.confirm("请登录/注册后再进行结算操作噢~！");
                if (!bool) {
                    return;
                } else {
                    this.goLogin();
                }
            }
        },
        // 从购物车中删除商品
        delFromCart(specId) {
            // console.log(specId);

            var bool = window.confirm("确认从购物车中移除该商品吗？");
            if (!bool) {
                return;
            }

            // 删除cookie中的商品
            var shopcartList = app.getShopcartList();
            for (var i = 0 ; i < shopcartList.length ; i ++) {
                var tmpItem = shopcartList[i];
                if (tmpItem.specId == specId) {
                    shopcartList.splice(i, 1);
                    break;
                }
            }
            // 重新放入cookie，更新一下
            app.setCookie("shopcart", JSON.stringify(shopcartList));
            this.shopcartList = shopcartList;

            // 清除选中项
            var specIds = this.specIds;
            for (var i = 0 ; i < specIds.length ; i++) {
                var tmpSpecId = specIds[i];
                if (specId == tmpSpecId) {
                    specIds.splice(i, 1);
                }
            }
            this.reCalItemsCountsAndAmount();

            // 如果用户是已经登录状态，需要再把redis中的购物车商品删除
            var userIsLogin = this.userIsLogin;
            if (userIsLogin) {
                var userInfo = this.userInfo;
                var serverUrl = app.serverUrl;
                axios.defaults.withCredentials = true;
                axios.post(
                        serverUrl + '/shopcart/del?userId=' + userInfo.id + '&itemSpecId=' + specId,
                        {},
                        {
                            headers: {
                                'headerUserId': userInfo.id,
                                'headerUserToken': userInfo.userUniqueToken
                            }
                        })
                        .then(res => {
                            if (res.data.status == 200) {

                            } else if (res.data.status == 500) {
                                alert(res.data.msg);
                            }
                        });
            }

        },
        // 重新计算购物车中选中的件数以及总价格
        reCalItemsCountsAndAmount() {
            var specIds = this.specIds;
            if (specIds == null || specIds == '' || specIds == undefined || specIds.length == 0) {
                this.allSelectedCounts = 0;
                this.totalAmount = 0;
            } else {
                // 把specIds和cookie中的购物车进行对比
                this.allSelectedCounts = specIds.length;

                var shopcartList = app.getShopcartList();

                var totalAmount = 0;
                // debugger;
                for (var i = 0 ; i < shopcartList.length ; i ++) {
                    var tmpItem = shopcartList[i];

                    for (var j = 0 ; j < specIds.length ; j ++) {
                        var selectSpecId = specIds[j];
                        if (tmpItem.specId == selectSpecId) {
                            totalAmount += tmpItem.priceDiscount * tmpItem.buyCounts;
                        }
                    }
                }
                this.totalAmount = totalAmount;
            }
        },
        // 全选与反选
        checkedAll() {
            var _this = this;
            // console.log(_this.specIds);
            // console.log(_this.allChecked);
            if (_this.allChecked) { //实现反选
                _this.specIds = [];
            } else { //实现全选
                _this.specIds = [];
                this.shopcartList.forEach(function(item, index) {
                    _this.specIds.push(item.specId);
                });
            }
            this.reCalItemsCountsAndAmount();
        },
        renderShopcart() {
            var shopcartList = app.getShopcartList();

            // console.log(shopcartList);
            // this.shopcartList = shopcartList;

            if (shopcartList.length <= 0) {
                return;
            }

            // 刷新购物车中价格，以防长时间未登录网址，价格发生变动
            // 拼接规格ids
            var itemSpecIds = "";
            for (var i = 0 ; i < shopcartList.length ; i ++) {
                var tmpSpecId = shopcartList[i].specId;
                itemSpecIds += tmpSpecId;
                if (i < shopcartList.length-1) {
                    itemSpecIds += ",";
                }
            }
            // 1001，2002，3003，4004

            // 请求后端获得最新数据
            var serverUrl = app.serverUrl;
                axios.defaults.withCredentials = true;
                axios.get(
                        serverUrl + '/items/refresh?itemSpecIds=' + itemSpecIds,
                        {},)
                        .then(res => {
                            if (res.data.status == 200) {
                                var newItemList = res.data.data;
                                // 删除现有购物车cookie
                                app.deleteCookie("shopcart");
                                // console.log(newItemList);
                                // 拿到最新商品数据以后，重新组合成购物车数据
                                for (var i = 0 ; i < newItemList.length ; i ++) {
                                    var tmpNewItem = newItemList[i];
                                    var tmpNewItemSpecId = tmpNewItem.specId;
                                    var buyCounts = this.getBuyCountsFromCookieShopcartList(shopcartList, tmpNewItemSpecId);
                                    // console.log(buyCounts);

                                    // 构建购物车商品对象
                                    var shopcartItem = new app.ShopcartItem(tmpNewItem.itemId,
                                                                            tmpNewItem.itemImgUrl,
                                                                            tmpNewItem.itemName,
                                                                            tmpNewItem.specId,
                                                                            tmpNewItem.specName,
                                                                            buyCounts,
                                                                            tmpNewItem.priceDiscount,
                                                                            tmpNewItem.priceNormal);
                                    // 添加商品至购物车list
                                    app.addItemToShopcart(shopcartItem);
                                }
                                // 重新获取cookie中的商品list渲染到页面
                                shopcartList = app.getShopcartList();
                                // console.log(shopcartList);
                                this.shopcartList = shopcartList;
                            } else if (res.data.status == 500) {
                                alert(res.data.msg);
                            }
                        });


        },
        getBuyCountsFromCookieShopcartList(shopcartList, specId) {
            for (var i = 0 ; i < shopcartList.length ; i ++) {
                var tmpSpecId = shopcartList[i].specId;
                if (tmpSpecId == specId) {
                    return shopcartList[i].buyCounts;
                }
            }
        },
        goToShopcart() {
            window.location.href = "shopcart.html";
        },
        doSearch() {
            var keywords = this.keywords;
            // console.log(keywords);
            if (keywords == null || keywords == undefined || keywords == '') {
                alert("搜索内容不能为空");
                return;
            }
            // window.location.href = "search.html?keywords=" + keywords;
            window.open("search.html?keywords=" + keywords);
        },
        goLogin() {
            window.location.href = "login.html?returnUrl=shopcart.html";
        },
        // 打开商品详情页面
        showItemDetail(itemId){
            window.open("item.html?itemId=" + itemId);
        },
        // 通过cookie判断用户是否登录
        judgeUserLoginStatus() {
            var userCookie = app.getCookie("user");
            if (userCookie != null && userCookie != undefined && userCookie != '') {
                var userInfoStr = decodeURIComponent(userCookie);
                // console.log(userInfo);
                if (userInfoStr != null && userInfoStr != undefined && userInfoStr != '') {
                    var userInfo = JSON.parse(userInfoStr);
                    // 判断是否是一个对象
                    if ( typeof(userInfo)  == "object" ) {
                        this.userIsLogin = true;
                        // console.log(userInfo);
                        this.userInfo = userInfo;
                    } else {
                        this.userIsLogin = false;
                        this.userInfo = {};
                    }
                }
            } else {
                this.userIsLogin = false;
                this.userInfo = {};
            }
        }
    }
});