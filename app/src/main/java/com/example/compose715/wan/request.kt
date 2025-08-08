import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// 定义数据模型
data class WanResponse<T>(
    val errorCode: Int,
    val errorMsg: String,
    val data: T?
)

data class Article(
    val id: Int,
    val title: String,
    val author: String,
    val link: String,
    val niceDate: String
)

data class ArticleList(
    val curPage: Int,
    val datas: List<Article>,
    val pageCount: Int,
    val total: Int
)

// 定义API接口
interface WanApiService {
    @GET("article/list/0/json")
    suspend fun getArticleList(@Query("page") page: Int = 0): WanResponse<ArticleList>
}

// 创建网络请求客户端
object WanRetrofitClient {
    private const val BASE_URL = "https://www.wanandroid.com/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .build()

    val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val wanApiService: WanApiService = retrofit.create(WanApiService::class.java)
}