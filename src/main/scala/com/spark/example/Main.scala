package com.spark.example
// Imports
import com.couchbase.spark.query.QueryOptions
import org.apache.spark.sql.Row
import org.apache.spark.sql.streaming.Trigger
import org.apache.spark.sql.types.{IntegerType, StringType, StructField, StructType}

object Main extends App {
  def testKafka(): Unit = {
    // easily convert Scala objects to DataFrames / Datasets
    import spark.implicits._

    val df = spark
      .readStream
      .format("kafka")
      .option("kafka.bootstrap.servers", "localhost:9092")
      .option("subscribe", "test-topic")
      .option("startingOffsets", "latest")
      .load()

    df.printSchema()

    val messages = df.selectExpr("CAST(key AS STRING)", "CAST(value AS STRING)")
      .as[(String, String)]

    val query = messages
      .writeStream
      .outputMode("append")
      .format("console")
      .trigger(Trigger.ProcessingTime("5 seconds"))
      .start()

    query.awaitTermination()
  }

  def testCouchbase(): Unit = {
    val df = spark.read.format("couchbase.query")
      .option(QueryOptions.Bucket, "beer-sample")
      .option(QueryOptions.Scope, "_default")
      .option(QueryOptions.Collection, "_default")
      .load()

    df.show(10, truncate = false)

    println(df.count())
  }

  def testGCS(): Unit = {
    val schema = StructType(Seq(
      StructField("id", IntegerType, nullable = false),
      StructField("name", StringType, nullable = false),
      StructField("price", IntegerType, nullable = false),
      StructField("date", StringType, nullable = false),
      StructField("hour", StringType, nullable = false)
    ))

    val data = Seq(
      Row(1, "iphone", 29, "2025-03-07", "01"),
      Row(2, "laptop", 35, "2025-03-07", "02"),
      Row(3, "book", 25, "2025-03-08", "01"),
      Row(3, "bag", 18, "2025-03-08", "02"),
    )

    val rdd = spark.sparkContext.parallelize(data)
    val df = spark.createDataFrame(rdd, schema)

    df.show(truncate = false)

    df.write.mode("overwrite").partitionBy("date", "hour").parquet(argsMap("output-path"))
  }


  val spark = createSparkSession("spark-app", isLocal = true)
  val argsMap = parseArgs(args)

//  testKafka()
  testCouchbase()
}