package ar.edu.unq.epersgeist.persistencia.dao.mongo;

import ar.edu.unq.epersgeist.persistencia.dao.mongo.dto.DatoSensor;
import ar.edu.unq.epersgeist.persistencia.dao.mongo.dto.SucesoConteo;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface EstadisticaMongoDAO extends MongoRepository<DatoSensor, String> {

    @Aggregation(pipeline ={
            "{$match: {temperatura: {$exists: true}}}",
            "{$group: {_id: '$ubicacion', 'promedio':{$avg:'$temperatura.grados'}}}",
            "{$match: {'promedio' : {$lt: 5}}}",
            "{$project: {_id: 1}}",
    })
    List<String> ubicacionesFrias();

    @Aggregation(pipeline = {
            "{$project: {" +
                    "  _id: 1," +
                    "  ubicacion: 1," +
                    "  sensor_id: 1," +
                    "  medicion: {$switch: {branches: [" +
                    "    {case: {$ne: [{$type: '$decibeles'}, 'missing']}, then: 'sonido'}," +
                    "    {case: {$ne: [{$type: '$temperatura'}, 'missing']}, then: 'temperatura'}," +
                    "    {case: {$ne: [{$type: '$presionAtmosferica'}, 'missing']}, then: 'presion'}" +
                    "  ], default: '$$REMOVE'}}," +
                    "  evento: {$switch: {branches: [" +
                    "    {case: {$ne: [{$type: '$decibeles'}, 'missing']}, then: 'Exorcismo'}," +
                    "    {case: {$ne: [{$type: '$temperatura'}, 'missing']}, then: 'Invocacion'}," +
                    "    {case: {$ne: [{$type: '$presionAtmosferica'}, 'missing']}, then: 'Ubicacion detectada'}" +
                    "  ], default: 'Desconocida'}}," +
                    "  resultado_sensor: {$switch: {branches: [" +
                    "    {case: {$ne: [{$type: '$decibeles'}, 'missing']}, then: {valor: '$decibeles', medida: 'dB'}}," +
                    "    {case: {$ne: [{$type: '$temperatura'}, 'missing']}, then: {valor: '$temperatura.grados', medida: '°C'}}," +
                    "    {case: {$ne: [{$type: '$presionAtmosferica'}, 'missing']}, then: {valor: '$presionAtmosferica', medida: 'hPa'}}" +
                    "  ], default: '$$REMOVE'}}," +
                    "  fecha: '$fecha'" +
                    "}}",
            "{$out: 'datos_normalizados'}"
    })
    void normalize();

    @Aggregation(pipeline = {
            "{$match: {decibeles: {$gt: 85}}}",
            "{$group: {_id: '$ubicacion'}}",
            "{$project: {_id: 1}}"
    })
    List<String> ubicacionesConflictivas();

    @Aggregation(pipeline = """
        {
          $group: {
            _id: {
              $switch: {
                branches: [
                  { case: { $eq: ["$sensor_id", null] }, then: "sucesos desconocidos" },
                  { case: { $and: [{ $ne: [{ $type: "$decibeles" }, "missing"] }, { $gt: ["$decibeles", 85] }]}, then: "exorcismos" },
                  { case: { $and: [{ $ne: [{ $type: "$temperatura" }, "missing"] }, { $lt: ["$temperatura.grados", 0] }]}, then: "invocaciones demoniacas" }
                ],
                default: "otro"
              }
            },
            cantidad: { $sum: 1 }
          }
        }
    """)
    List<SucesoConteo> contarPorTipoDeSuceso();
}
