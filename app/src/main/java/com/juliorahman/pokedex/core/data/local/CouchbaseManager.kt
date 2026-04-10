package com.juliorahman.pokedex.core.data.local

import android.content.Context
import com.couchbase.lite.CouchbaseLite
import com.couchbase.lite.DataSource
import com.couchbase.lite.Database
import com.couchbase.lite.Expression
import com.couchbase.lite.MutableDocument
import com.couchbase.lite.Ordering
import com.couchbase.lite.QueryBuilder
import com.couchbase.lite.SelectResult
import com.google.gson.Gson
import com.juliorahman.pokedex.core.domain.model.Pokemon
import com.juliorahman.pokedex.core.domain.model.PokemonDetail
import com.couchbase.lite.Collection as CouchbaseCollection

class CouchbaseManager(
    context: Context,
) {
    private val gson = Gson()
    private val database: Database
    private val collection: CouchbaseCollection

    init {
        CouchbaseLite.init(context.applicationContext)
        database = Database(DATABASE_NAME)
        collection = database.getCollection(COLLECTION_NAME)
            ?: database.createCollection(COLLECTION_NAME)
    }

    fun savePokemonList(list: List<Pokemon>) {
        if (list.isEmpty()) return

        val orderedNames = getListManifest().toMutableList()

        list.forEach { pokemon ->
            val existing = getPokemonCacheDocument(pokemon.name)
            val updatedDocument =
                (existing ?: PokemonCacheDocument(name = pokemon.name))
                    .copy(hasListEntry = true)

            savePokemonCacheDocument(updatedDocument)

            if (!orderedNames.contains(pokemon.name)) {
                orderedNames.add(pokemon.name)
            }
        }

        saveListManifest(orderedNames)
    }

    fun getPokemonList(): List<Pokemon> {
        val manifestNames = getListManifest()
        if (manifestNames.isNotEmpty()) {
            return manifestNames.mapNotNull { name ->
                getPokemonCacheDocument(name)
                    ?.takeIf { it.hasListEntry }
                    ?.let { Pokemon(name = it.name) }
            }
        }

        val pokemon = mutableListOf<Pokemon>()

        QueryBuilder
            .select(SelectResult.property(FIELD_NAME))
            .from(DataSource.collection(collection))
            .where(
                Expression.property(FIELD_DOC_TYPE)
                    .equalTo(Expression.string(DOCUMENT_TYPE_POKEMON))
                    .and(
                        Expression.property(FIELD_HAS_LIST_ENTRY)
                            .equalTo(Expression.booleanValue(true)),
                    ),
            )
            .orderBy(Ordering.property(FIELD_NAME).ascending())
            .execute()
            .forEach { result ->
                result.getString(FIELD_NAME)?.let { pokemon.add(Pokemon(name = it)) }
            }

        return pokemon
    }

    fun savePokemonDetail(detail: PokemonDetail) {
        val existing = getPokemonCacheDocument(detail.name)
        val updatedDocument =
            (existing ?: PokemonCacheDocument(name = detail.name)).copy(
                name = detail.name,
                abilities = detail.abilities,
            )

        savePokemonCacheDocument(updatedDocument)
    }

    fun getPokemonDetail(name: String): PokemonDetail? {
        val cachedDocument = getPokemonCacheDocument(name) ?: return null
        val abilities = cachedDocument.abilities ?: return null

        return PokemonDetail(
            name = cachedDocument.name,
            abilities = abilities,
        )
    }

    private fun getPokemonCacheDocument(name: String): PokemonCacheDocument? {
        val document = collection.getDocument(documentId(name)) ?: return null
        return gson.fromJson(document.toJSON(), PokemonCacheDocument::class.java)
    }

    private fun savePokemonCacheDocument(document: PokemonCacheDocument) {
        val mutableDocument = MutableDocument(documentId(document.name))
        mutableDocument.setJSON(gson.toJson(document))
        collection.save(mutableDocument)
    }

    private fun getListManifest(): List<String> {
        val document = collection.getDocument(LIST_MANIFEST_DOCUMENT_ID) ?: return emptyList()
        return gson.fromJson(document.toJSON(), PokemonListManifest::class.java)
            ?.pokemonNames.orEmpty()
    }

    private fun saveListManifest(names: List<String>) {
        val manifest = PokemonListManifest(pokemonNames = names)
        val mutableDocument = MutableDocument(LIST_MANIFEST_DOCUMENT_ID)
        mutableDocument.setJSON(gson.toJson(manifest))
        collection.save(mutableDocument)
    }

    private fun documentId(name: String): String = "pokemon::${name.lowercase()}"

    private data class PokemonCacheDocument(
        val docType: String = DOCUMENT_TYPE_POKEMON,
        val name: String,
        val hasListEntry: Boolean = false,
        val abilities: List<String>? = null,
    )

    private data class PokemonListManifest(
        val docType: String = DOCUMENT_TYPE_LIST_MANIFEST,
        val pokemonNames: List<String> = emptyList(),
    )

    private companion object {
        const val DATABASE_NAME = "pokedex_couchbase"
        const val COLLECTION_NAME = "pokemon"
        const val LIST_MANIFEST_DOCUMENT_ID = "pokemon::manifest"
        const val DOCUMENT_TYPE_POKEMON = "pokemon"
        const val DOCUMENT_TYPE_LIST_MANIFEST = "pokemon_list_manifest"
        const val FIELD_DOC_TYPE = "docType"
        const val FIELD_NAME = "name"
        const val FIELD_HAS_LIST_ENTRY = "hasListEntry"
    }
}
