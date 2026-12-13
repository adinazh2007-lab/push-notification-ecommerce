package kz.nku.push.repository;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.Sorts;
import kz.nku.push.model.PushNotification;
import org.bson.Document;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Updates.inc;

/** MongoDB implementation of the repository. Uses a numeric "id" field like the SQL table. */
public class MongoPushNotificationRepository implements PushNotificationRepository {

    private final MongoClient client;
    private final MongoCollection<Document> collection;
    private final MongoCollection<Document> counters;

    public MongoPushNotificationRepository(String uri, String databaseName) {
        this.client = MongoClients.create(uri);
        MongoDatabase db = client.getDatabase(databaseName);
        this.collection = db.getCollection("push_notifications");
        this.counters = db.getCollection("counters");
    }

    /** Auto-increment id, the same behaviour as SERIAL in PostgreSQL. */
    private long nextId() {
        Document counter = counters.findOneAndUpdate(
                eq("_id", "push_notifications"),
                inc("seq", 1L),
                new FindOneAndUpdateOptions().upsert(true).returnDocument(ReturnDocument.AFTER));
        return ((Number) counter.get("seq")).longValue();
    }

    @Override
    public PushNotification save(PushNotification n) {
        n.setId(nextId());
        collection.insertOne(toDocument(n));
        return n;
    }

    @Override
    public Optional<PushNotification> findById(Long id) {
        Document doc = collection.find(eq("id", id)).first();
        return doc == null ? Optional.empty() : Optional.of(fromDocument(doc));
    }

    @Override
    public List<PushNotification> findAll() {
        List<PushNotification> list = new ArrayList<>();
        for (Document doc : collection.find().sort(Sorts.ascending("id"))) {
            list.add(fromDocument(doc));
        }
        return list;
    }

    @Override
    public boolean update(PushNotification n) {
        Document changes = new Document("userId", n.getUserId())
                .append("title", n.getTitle())
                .append("message", n.getMessage())
                .append("type", n.getType())
                .append("status", n.getStatus());
        return collection.updateOne(eq("id", n.getId()), new Document("$set", changes)).getMatchedCount() > 0;
    }

    @Override
    public boolean deleteById(Long id) {
        return collection.deleteOne(eq("id", id)).getDeletedCount() > 0;
    }

    @Override
    public String getStorageName() {
        return "MongoDB";
    }

    private Document toDocument(PushNotification n) {
        return new Document("id", n.getId())
                .append("userId", n.getUserId())
                .append("title", n.getTitle())
                .append("message", n.getMessage())
                .append("type", n.getType())
                .append("status", n.getStatus())
                .append("createdAt", Date.from(n.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant()));
    }

    private PushNotification fromDocument(Document d) {
        PushNotification n = new PushNotification();
        n.setId(((Number) d.get("id")).longValue());
        n.setUserId(((Number) d.get("userId")).longValue());
        n.setTitle(d.getString("title"));
        n.setMessage(d.getString("message"));
        n.setType(d.getString("type"));
        n.setStatus(d.getString("status"));
        Date created = d.getDate("createdAt");
        n.setCreatedAt(created == null ? null
                : LocalDateTime.ofInstant(created.toInstant(), ZoneId.systemDefault()));
        return n;
    }
}
