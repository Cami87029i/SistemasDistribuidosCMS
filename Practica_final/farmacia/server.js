const express= require('express');
const app= express();
const{graphqlHTTP}=require('express-graphql');
const{
    GraphQLSchema, GraphQLString, GraphQLObjectType,
    GraphQLInt, GraphQLFloat, GraphQLBoolean, GraphQLNonNull,
    GraphQLList
}=require('graphql');
const {Datatypes, Sequelize}=require('sequelize');
const sequelize= new Sequelize('bd_recetas', 'root', '', {
    host: 'localhost',
    dialect: 'mysql'
});
const RecetaModel= sequelize.define('Receta',{
    codigo:{type:Datatypes.STRING, primaryKey:true},
    ci_paciente:{type:Datatypes.STRING},
    nombre_paciente:{type:Datatypes.STRING},
    fecha:{type:Datatypes.DATEONLY},
    diagnostico:{type:Datatypes.STRING},
    medicamento_prescrito:{type:Datatypes.STRING},
    estado:{type:Datatypes.STRING},
},{ tableName: 'recetas', timestamps: false});
const RecetaType= new GraphQLObjectType({
    name: 'Receta',
    fields:{
        codigo:{type: GraphQLString},
        ci_paciente:{type: GraphQLString},
        nombre_paciente:{type: GraphQLObjectType},
        fecha:{type: GraphQLString},
        diagnostico:{type: GraphQLString},
        medicamento_prescrito:{type: GraphQLString},
        estado: {type: GraphQLString},
    },
});
const ValidarType= new GraphQLObjectType({
    name: 'Validar',
    fields:{
        valida:{type: GraphQLBoolean},
        mensaje:{type: GraphQLString},
        receta:{type: RecetaType},
    },
});
const RootQuery= new GraphQLObjectType({
    name: 'RootQuery',
    fields:{
        receta:{
            type: new GraphQLList(RecetaType),
                resolve:()=>Receta.findAll(),
        },
        receta:{
            type: RecetaType,
            args: {codigo:{type: new GraphQLNonNull(GraphQLString)}},
            resolve:(_,args)=>Receta.findOne({where:{codigo: args.codigo} }),
        },
        vvalidarReceta: {
            type: ValidarType,
            args: {
        codigo: { type: new GraphQLNonNull(GraphQLString) },
        ci: { type: new GraphQLNonNull(GraphQLString) },
        },
        resolve: async (_, args) => {
        const receta = await Receta.findOne({ where: { codigo: args.codigo } });

        if (!receta) {
            return { valida: false, mensaje: 'La receta no existe', receta: null };
        }
        if (receta.estado === 'vendida') {
            return { valida: false, mensaje: 'La receta ya fue utilizada', receta };
        }
            return { valida: true, mensaje: 'Receta habilitada para la venta', receta };
        },
    },
    },
});
app.use('/graphql',graphqlHTTP({schema, graphqli: true}) );
app.listen(4000, ()=> console.log('Server en: http://localhost:4000'));