// MongoDB: database and collection for Push Notifications
// Run:  mongosh mongo.js
db = db.getSiblingDB("ecommerce");

db.createCollection("push_notifications", {
  validator: {
    $jsonSchema: {
      bsonType: "object",
      required: ["id", "userId", "title", "message", "type", "status", "createdAt"],
      properties: {
        id:      { bsonType: "long" },
        userId:  { bsonType: "long" },
        title:   { bsonType: "string", maxLength: 100 },
        message: { bsonType: "string" },
        type:    { enum: ["ORDER_UPDATE", "PROMOTION", "CART_REMINDER", "PRICE_DROP"] },
        status:  { enum: ["PENDING", "SENT", "READ"] },
        createdAt: { bsonType: "date" }
      }
    }
  }
});
db.push_notifications.createIndex({ id: 1 }, { unique: true });

db.push_notifications.insertMany([
  { id: NumberLong(1), userId: NumberLong(101), title: "Order shipped", message: "Your order #1021 is on the way and will arrive tomorrow.", type: "ORDER_UPDATE", status: "SENT", createdAt: new Date() },
  { id: NumberLong(2), userId: NumberLong(102), title: "Winter sale", message: "Up to 40% off on jackets this weekend only.", type: "PROMOTION", status: "PENDING", createdAt: new Date() }
]);
// keep the id counter in sync with the Java app
db.counters.updateOne({ _id: "push_notifications" }, { $set: { seq: NumberLong(2) } }, { upsert: true });
