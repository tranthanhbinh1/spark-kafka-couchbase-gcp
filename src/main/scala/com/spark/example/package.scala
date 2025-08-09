package com.spark

import org.apache.spark.sql.SparkSession

package object example {
  def createSparkSession(appName: String, isLocal: Boolean): SparkSession = {
    val sparkSession = SparkSession
      .builder()
      .config("spark.sql.caseSensitive", "true")
      .appName(appName)

    if (isLocal) {
      sparkSession
        .config("spark.driver.memory", "2g")
        .config("spark.driver.bindAddress", "127.0.0.1") // https://stackoverflow.com/questions/52133731/how-to-solve-cant-assign-requested-address-service-sparkdriver-failed-after
        .config("spark.couchbase.connectionString", "127.0.0.1")
        .config("spark.couchbase.username", "admin")
        .config("spark.couchbase.password", "123456")
        .config("spark.kafka.bootstrap.servers", "localhost:9092")
        .master("local[*]")
    }

    sparkSession.getOrCreate()
  }

  def parseArgs(args: Array[String]): Map[String, String] = {
    val argsMap = args.sliding(2, 2).collect {
      case Array(key, value) if key.startsWith("--") => key.stripPrefix("--") -> value
    }.toMap

    argsMap
  }
}