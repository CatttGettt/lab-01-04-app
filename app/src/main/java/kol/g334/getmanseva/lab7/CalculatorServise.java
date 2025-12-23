package kol.g334.getmanseva.lab7;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface CalculatorServise {

    @GET("add")
    Call<String> add(
            @Query("a") String a,
            @Query("b") String b
    );

    @GET("subtract")
    Call<String> subtract(
            @Query("a") String a,
            @Query("b") String b
    );

    @GET("multiply")
    Call<String> multiply(
            @Query("a") String a,
            @Query("b") String b
    );

    @GET("divide")
    Call<String> divide(
            @Query("a") String a,
            @Query("b") String b
    );

    @GET("sin")
    Call<String> sin(@Query("a") String a);

    @GET("cos")
    Call<String> cos(@Query("a") String a);

    @GET("tan")
    Call<String> tan(@Query("a") String a);

    @GET("sqrt")
    Call<String> sqrt(@Query("a") String a);

}
