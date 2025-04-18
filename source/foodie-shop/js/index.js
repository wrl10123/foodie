
var index = new Vue({
    el: "#index",
    data: {
        carouselList: [],
        categoryList: [],
        sixNewItemsList: [],

        userIsLogin: false,
        userInfo: {},

        keywords: null,
        catIndex: 0,			// 用于懒加载判断每次的幅度
        isScrolling: true,

        shopcartItemCounts: 0,	// 购物车中商品的数量
    },
    created() {
        // var me = this;
        // 用户cookie操作
        var userCookie = app.getCookie("user");
        if (userCookie != null && userCookie != undefined && userCookie != '') {
            var userInfoStr = decodeURIComponent(userCookie);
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

        // 渲染轮播图
        this.renderCarousel();
        // 渲染分类
        this.renderCategorys();
        // 渲染分类下最新商品
        // this.renderSixNewItems();

        // 从购物车中拿到商品的数量
        this.shopcartItemCounts = app.getShopcartItemCounts();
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
            window.open("catItems.html?searchType=searchItems&keywords=" + keywords);
            // window.open("search.html?searchType=searchItems&keywords=" + keywords);
        },
        renderSixNewItems() {

            var serverUrl = app.serverUrl;
            var categoryList = this.categoryList;
            var catIndex = this.catIndex;

            var rootCat = categoryList[catIndex];
            if (rootCat == undefined || rootCat == null || rootCat == '') {
                return;
            }
            var rootCatId = rootCat.id;

            catIndex++;
            this.catIndex = catIndex;

            // 获得各个分类下的最新6个商品
            axios.get(serverUrl + '/index/sixNewItems/' + rootCatId, {})
                .then(res => {
                    if (res.data.status == 200) {
                        var sixNewItemsListTemp = res.data.data
                        var sixNewItemsList = this.sixNewItemsList;
                        sixNewItemsList.push(sixNewItemsListTemp[0]);
                        this.sixNewItemsList = sixNewItemsList;
                        // console.log(sixNewItemsList);
                        this.isScrolling = false;	// 加载完毕以后表示下次可以继续滚动加载
                    }
                });
        },

        renderCarousel() {
            var serverUrl = app.serverUrl;
            // 获得轮播图
            axios.get(serverUrl + '/index/carousel', {})
                .then(res => {
                    if (res.data.status == 200) {
                        var carouselList = res.data.data
                        this.carouselList = carouselList;


                        var $slider = $('#demo-slider-0');

                        for (var i = 0; i < carouselList.length; i++) {
                            var type = carouselList[i].type;
                            var catId = carouselList[i].catId;
                            var itemId = carouselList[i].itemId;
                            var catOrItemId = "";

                            if (type == 1) {
                                catOrItemId = itemId;
                            }
                            if (type == 2) {
                                catOrItemId = catId;
                            }

                            catOrItemId = encodeURI(catOrItemId);

                            var cal = '<li class="" style="background: ' + carouselList[i].backgroundColor +
                                ';">' +
                                '<a href=javascript:showPage(' + type + ',\"'+catOrItemId+'\");><img src="' + carouselList[i].imageUrl + '" /></a>' +
                                '</li>';
                            $slider.flexslider();
                            $slider.data('flexslider').addSlide(cal);
                        }

                        // <li class="banner4"><a><img src="images/ad4.jpg" /></a></li>

                        // console.log($slider.flexslider('count'));
                        $slider.flexslider('removeSlide', 0);

                        // var img1 = '<li><img src="http://122.152.205.72:88/group1/M00/00/02/CpoxxFvJanCAMgx0AAU6szwbghI657.png" />';
                        // $slider.flexslider('addSlide', img1);
                    }
                });
        },
        renderCategorys() {
            var serverUrl = app.serverUrl;

            // 获得商品分类 - 大分类
            axios.get(
                    serverUrl + '/index/cats', {})
                .then(res => {

                    if (res.data.status == 200) {
                        var categoryList = res.data.data
                        this.categoryList = categoryList;

                        var rootCatHtml = "";
                        for (var i = 0; i < categoryList.length; i++) {

                            var cat = categoryList[i];
                            rootCatHtml += '' +
                                '<li class="appliance js_toggle relative">' +
                                '<div class="category-info">' +
                                '<h3 class="category-name b-category-name">' +
                                '<i><img src="' + cat.logo + '"></i>' +
                                '<a class="ml-22" title="' + cat.name + '">' + cat.name + '</a>' +
                                '</h3>' +
                                '<em>&gt;</em></div>' +
                                '<div class="menu-item menu-in top">' +
                                '<div class="area-in">' +
                                '<div class="area-bg">' +
                                '<div class="menu-srot">' +
                                '<div class="sort-side" rootCatId="' + cat.id + '"></div>' +
                                '</div>' +
                                '</div>' +
                                '</div>' +
                                '</div>' +
                                '<b class="arrow"></b>' +
                                '</li>';
                        }
                        var $leftNav = $('#js_climit_li');
                        $leftNav.html(rootCatHtml);

                        $("li").hover(function () {
                            // debugger;
                            $(".category-content .category-list li.first .menu-in").css("display",
                                "none");
                            $(".category-content .category-list li.first").removeClass("hover");

                            var meLi = $(this);

                            var subWapper = $(this).children("div.menu-in").children("div.area-in")
                                .children("div.area-bg").children("div.menu-srot").children(
                                    "div.sort-side");
                            // console.log(subWapper.html());
                            var subCatHtml = subWapper.html();
                            var rootCatId = subWapper.attr("rootCatId");
                            // console.log(rootCatId);
                            // 如果该节点下没有内容，则发起请求查询子分类并且渲染到页面，如果有的话就不查询了（懒加载模式）
                            if (subCatHtml == null || subCatHtml == '' || subCatHtml == undefined) {
                                if (rootCatId != undefined && rootCatId != null && rootCatId != '') {
                                    // 根据root分类id查询该分类下的所有子分类
                                    axios.get(
                                            serverUrl + '/index/subCat/' + rootCatId, {})
                                        .then(res => {
                                            if (res.data.status == 200) {
                                                var catList = res.data.data
                                                // this.catList = catList;
                                                // debugger;
                                                var subRenderHtml = '';
                                                for (var i = 0; i < catList.length; i++) {
                                                    var cat = catList[i];
                                                    subRenderHtml += '' +
                                                        '<dl class="dl-sort">' +
                                                        '<dt><span title="' + cat.name + '">' +
                                                        cat.name + '</span></dt>';

                                                    // 拼接第三级分类
                                                    var subCatList = cat.subCatList;
                                                    for (var j = 0; j < subCatList.length; j++) {
                                                        var subCat = subCatList[j];
                                                        subRenderHtml += '<dd><a title="' + subCat
                                                            .subName + '" href="catItems.html?searchType=catItems&catId='+ subCat.subId +'" target="_blank"><span>' +
                                                            subCat.subName + '</span></a></dd>'
                                                    }

                                                    subRenderHtml += '</dl>';
                                                }
                                                subWapper.html(subRenderHtml);
                                                meLi.addClass("hover");
                                                meLi.children("div.menu-in").css("display",
                                                    "block");
                                            }
                                        });
                                }
                                // var renderHtml = ''
                                // 	+ '<dl class="dl-sort">'
                                // 		+ '<dt><span title="大包装">大包装</span></dt>'
                                // 		+ '<dd><a title="蒸蛋糕" href="#"><span>蒸蛋糕</span></a></dd>'
                                // 		+ '<dd><a title="脱水蛋糕" href="#"><span>脱水蛋糕</span></a></dd>'
                                // 		+ '<dd><a title="瑞士卷" href="#"><span>瑞士卷</span></a></dd>'
                                // 		+ '<dd><a title="软面包" href="#"><span>软面包</span></a></dd>'
                                // 		+ '<dd><a title="马卡龙" href="#"><span>马卡龙</span></a></dd>'
                                // 		+ '<dd><a title="千层饼" href="#"><span>千层饼</span></a></dd>'
                                // 		+ '<dd><a title="甜甜圈" href="#"><span>甜甜圈</span></a></dd>'
                                // 		+ '<dd><a title="蒸三明治" href="#"><span>蒸三明治</span></a></dd>'
                                // 		+ '<dd><a title="铜锣烧" href="#"><span>铜锣烧</span></a></dd>'
                                // 	+ '</dl>'
                                // 	+ '<dl class="dl-sort">'
                                // 		+ '<dt><span title="两件套">两件套</span></dt>'
                                // 		+ '<dd><a title="蒸蛋糕" href="#"><span>蒸蛋糕</span></a></dd>'
                                // 		+ '<dd><a title="脱水蛋糕" href="#"><span>脱水蛋糕</span></a></dd>'
                                // 		+ '<dd><a title="瑞士卷" href="#"><span>瑞士卷</span></a></dd>'
                                // 		+ '<dd><a title="软面包" href="#"><span>软面包</span></a></dd>'
                                // 		+ '<dd><a title="马卡龙" href="#"><span>马卡龙</span></a></dd>'
                                // 		+ '<dd><a title="千层饼" href="#"><span>千层饼</span></a></dd>'
                                // 		+ '<dd><a title="甜甜圈" href="#"><span>甜甜圈</span></a></dd>'
                                // 		+ '<dd><a title="蒸三明治" href="#"><span>蒸三明治</span></a></dd>'
                                // 		+ '<dd><a title="铜锣烧" href="#"><span>铜锣烧</span></a></dd>'
                                // 	+ '</dl>';
                                // 	$(this)
                                // 		.children("div.menu-in")
                                // 		.children("div.area-in")
                                // 		.children("div.area-bg")
                                // 		.children("div.menu-srot")
                                // 		.children("div.sort-side")
                                // 		.html(renderHtml);
                            } else {
                                $(this).addClass("hover");
                                $(this).children("div.menu-in").css("display", "block");
                            }

                            // $(this).addClass("hover");
                            // $(this).children("div.menu-in").css("display", "block")
                        }, function () {
                            $(this).removeClass("hover")
                            $(this).children("div.menu-in").css("display", "none")
                        });
                        this.renderSixNewItems();
                    }
                });
        },
        getRequest() {},
        postRequest() {},
        logout() {
            var userId = this.userInfo.id;
            var serverUrl = app.serverUrl;

            axios.defaults.withCredentials = true;
            axios.post(serverUrl + '/passport/logout?userId=' + userId, {})
                .then(res => {
                    if (res.data.status == 200) {
                        window.location.href = "index.html";
                    } else if (res.data.status == 500) {
                        alert(res.data.msg);
                        return;
                    }
                });
        }
    }
});
