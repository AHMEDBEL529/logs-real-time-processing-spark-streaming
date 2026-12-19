import org.apache.spark.sql.SparkSession
import org.apache.spark.sql.functions.{substring, unix_timestamp}
import org.apache.spark.sql.types.{StringType, StructField, StructType, TimestampType}
import org.elasticsearch.hadoop.cfg.ConfigurationOptions

object Main {
  def main(args: Array[String]): Unit = {
    val esNodes = sys.env.getOrElse("ES_NODES", "127.0.0.1")
    val esPort = sys.env.getOrElse("ES_PORT", "9200")
    val esResource = sys.env.getOrElse("ES_RESOURCE", "index-2/logs-1")
    val inputDir = sys.env.getOrElse("STREAM_INPUT_DIR", "data")
    val checkpointDir = sys.env.getOrElse("CHECKPOINT_DIR", "checkpoint")

    val spark = SparkSession.builder()
      .config(ConfigurationOptions.ES_NODES, esNodes)
      .config(ConfigurationOptions.ES_PORT, esPort)
      .appName("STREAM_APP")
      .master("local[*]")
      .getOrCreate()

    import spark.implicits._
    spark.sparkContext.setLogLevel("ERROR")

    val schema = StructType(
      Array(
        StructField("protocol", StringType),
        StructField("HTTP_status", StringType),
        StructField("URL", StringType),
        StructField("path", StringType),
        StructField("IP", StringType),
        StructField("timestamp", TimestampType)
      )
    )

    val streamDF = spark.readStream
      .option("delimiter", ",")
      .schema(schema)
      .csv(inputDir)
      .withColumn(
        "time_stamp",
        (unix_timestamp($"timestamp", "yyyy-MM-dd HH:mm:ss.SSS") +
          substring($"timestamp", -6, 6).cast("float") / 1000000)
          .cast(TimestampType)
      )
      .drop("timestamp")

    streamDF.createOrReplaceTempView("SDF")
    val outDF = spark.sql("SELECT * FROM SDF")

    outDF.writeStream
      .format("org.elasticsearch.spark.sql")
      .option("checkpointLocation", checkpointDir)
      .outputMode("append")
      .start(esResource)
      .awaitTermination()
  }
}
