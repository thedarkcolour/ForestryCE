package forestry.core.engine.genetics.mutations;

import com.google.gson.JsonParseException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import forestry.api.IForestryApi;
import forestry.api.core.genetics.IMutationCondition;
import forestry.api.core.genetics.ISpecies;
import forestry.api.core.genetics.ISpeciesType;
import forestry.api.core.genetics.alleles.Allele;
import forestry.api.core.genetics.alleles.IChromosome;
import forestry.api.core.genetics.alleles.IKaryotype;
import forestry.api.core.machines.IForestryRecipe;
import forestry.core.engine.genetics.GenomeCodecs;
import forestry.core.features.GeneticsRecipeTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

import javax.annotation.Nullable;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

/**
 * A data-holder recipe representing a single mutation, loaded from a datapack. It is not a crafting recipe;
 * it piggybacks on Minecraft's recipe sync to load and network mutation data per species type.
 */
public record MutationRecipe(ResourceLocation speciesTypeId, ResourceLocation firstParentId,
							 ResourceLocation secondParentId, ResourceLocation resultId, float chance,
							 List<IMutationCondition> conditions,
							 Map<ResourceLocation, Allele<?>> resultAlleles) implements IForestryRecipe {

	@Nullable
	public <S extends ISpecies<?>> Mutation<S> toMutation(ISpeciesType<S, ?> type, Function<ResourceLocation, S> lookup) {
		S first = lookup.apply(this.firstParentId);
		S second = lookup.apply(this.secondParentId);
		S result = lookup.apply(this.resultId);
		if (first == null || second == null || result == null) {
			return null;
		}
		IKaryotype karyotype = type.getKaryotype();
		Map<IChromosome<?>, Allele<?>> resolved = new IdentityHashMap<>();
		this.resultAlleles.forEach((chromId, allele) -> {
			IChromosome<?> chrom = karyotype.getChromosome(chromId);
			if (chrom != null) {
				resolved.put(chrom, allele);
			}
		});
		return new Mutation<>(type, first, second, result, resolved, this.chance, this.conditions);
	}

	@Override
	public ItemStack getResultItem(HolderLookup.Provider lookupProvider) {
		return ItemStack.EMPTY;
	}

	@Override
	public RecipeType<?> getType() {
		return Objects.requireNonNull(GeneticsRecipeTypes.forType(this.speciesTypeId), () -> "No mutation recipe type for species type " + this.speciesTypeId).type();
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return Objects.requireNonNull(GeneticsRecipeTypes.forType(this.speciesTypeId), () -> "No mutation recipe type for species type " + this.speciesTypeId).serializer();
	}

	public static class Serializer implements RecipeSerializer<MutationRecipe> {
		private final ResourceLocation speciesTypeId;
		@Nullable
		private MapCodec<MutationRecipe> codec;
		@Nullable
		private StreamCodec<RegistryFriendlyByteBuf, MutationRecipe> streamCodec;

		public Serializer(ResourceLocation speciesTypeId) {
			this.speciesTypeId = speciesTypeId;
		}

		@Override
		public MapCodec<MutationRecipe> codec() {
			MapCodec<MutationRecipe> codec = this.codec;
			if (codec == null) {
				codec = buildCodec(this.speciesTypeId);
				this.codec = codec;
			}
			return codec;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, MutationRecipe> streamCodec() {
			StreamCodec<RegistryFriendlyByteBuf, MutationRecipe> streamCodec = this.streamCodec;
			if (streamCodec == null) {
				streamCodec = buildStreamCodec(this.speciesTypeId);
				this.streamCodec = streamCodec;
			}
			return streamCodec;
		}

		private static IKaryotype karyotype(ResourceLocation speciesTypeId) {
			ISpeciesType<?, ?> speciesType = IForestryApi.INSTANCE.getGeneticManager().getSpeciesTypeSafe(speciesTypeId);
			if (speciesType == null) {
				throw new JsonParseException("No species type is registered with id " + speciesTypeId + ", so its mutations cannot be read");
			}
			return speciesType.getKaryotype();
		}

		private static MapCodec<MutationRecipe> buildCodec(ResourceLocation speciesTypeId) {
			Codec<Map<ResourceLocation, Allele<?>>> resultAllelesCodec = GenomeCodecs.alleleMapCodec(karyotype(speciesTypeId));
			return RecordCodecBuilder.mapCodec(instance -> instance.group(
				ResourceLocation.CODEC.fieldOf("first").forGetter(MutationRecipe::firstParentId),
				ResourceLocation.CODEC.fieldOf("second").forGetter(MutationRecipe::secondParentId),
				ResourceLocation.CODEC.fieldOf("result").forGetter(MutationRecipe::resultId),
				Codec.FLOAT.fieldOf("chance").forGetter(MutationRecipe::chance),
				IMutationCondition.LIST_CODEC.optionalFieldOf("conditions", List.of()).forGetter(MutationRecipe::conditions),
				resultAllelesCodec.optionalFieldOf("result_alleles", Map.of()).forGetter(MutationRecipe::resultAlleles)
			).apply(instance, (first, second, result, chance, conditions, resultAlleles) -> new MutationRecipe(speciesTypeId, first, second, result, chance, conditions, resultAlleles)));
		}

		private static StreamCodec<RegistryFriendlyByteBuf, MutationRecipe> buildStreamCodec(ResourceLocation speciesTypeId) {
			IKaryotype karyotype = karyotype(speciesTypeId);
			StreamCodec<RegistryFriendlyByteBuf, Map<ResourceLocation, Allele<?>>> resultAllelesStreamCodec = GenomeCodecs.alleleMapStreamCodec(karyotype);

			return StreamCodec.of(
				// encode
				(buf, recipe) -> {
					ResourceLocation.STREAM_CODEC.encode(buf, recipe.firstParentId);
					ResourceLocation.STREAM_CODEC.encode(buf, recipe.secondParentId);
					ResourceLocation.STREAM_CODEC.encode(buf, recipe.resultId);
					buf.writeFloat(recipe.chance);
					IMutationCondition.LIST_STREAM_CODEC.encode(buf, recipe.conditions);
					resultAllelesStreamCodec.encode(buf, recipe.resultAlleles);
				},
				// decode
				buf -> {
					ResourceLocation first = ResourceLocation.STREAM_CODEC.decode(buf);
					ResourceLocation second = ResourceLocation.STREAM_CODEC.decode(buf);
					ResourceLocation result = ResourceLocation.STREAM_CODEC.decode(buf);
					float chance = buf.readFloat();
					List<IMutationCondition> conditions = IMutationCondition.LIST_STREAM_CODEC.decode(buf);
					Map<ResourceLocation, Allele<?>> resultAlleles = resultAllelesStreamCodec.decode(buf);
					return new MutationRecipe(speciesTypeId, first, second, result, chance, conditions, resultAlleles);
				}
			);
		}
	}
}
