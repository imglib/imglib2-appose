package net.imglib2.appose.utils;

import net.imglib2.Dimensions;

/**
 * Class representing the dimensionality of an image.
 * <p>
 * It is used to specify which dimensions of an image correspond to the X, Y, Z,
 * channel and time axes. The values of the axes are the indices of the
 * dimensions in the image, or -1 if the image does not have that axis. For
 * example, an AxisInfo with x=0, y=1, c=2, z=-1, t=-1 represents an image with
 * dimensions (X,Y,C), while an AxisInfo with x=0 y=1, z=2, c=-1, t=-1
 * represents an image with dimensions (X,Y,Z).
 *
 * @param x
 *            the index of the X axis, or -1 if the image does not have an X
 *            axis.
 * @param y
 *            the index of the Y axis, or -1 if the image does not have a Y
 *            axis.
 * @param c
 *            the index of the channel axis, or -1 if the image does not have a
 *            channel axis.
 * @param z
 *            the index of the Z axis, or -1 if the image does not have a Z
 *            axis.
 * @param t
 *            the index of the time axis, or -1 if the image does not have a
 *            time axis.
 */
public record AxisInfo( int x, int y, int c, int z, int t )
{

	public AxisInfo
	{
		// All the axes must map to distinct dimensions within their number.
		final int[] dims = { x, y, c, z, t };
		final String[] names = { "X", "Y", "C", "Z", "T" };
		final int n = nAxes();
		for ( int i = 0; i < dims.length; i++ )
		{
			if ( dims[ i ] >= n )
				throw new IllegalArgumentException( "The " + names[ i ] + " axis has index " + dims[ i ] + ", but the image has only " + n + " dimensions." );
			for ( int j = i + 1; j < dims.length; j++ )
				if ( dims[ j ] >= 0 && dims[ j ] == dims[ i ] )
					throw new IllegalArgumentException( "The " + names[ i ] + " and " + names[ j ] + " axes both map to dimension " + dims[ i ] + "." );
		}
	}

	public static final AxisInfo XY = of( "XY" );

	public static final AxisInfo XYC = of( "XYC" );

	public static final AxisInfo XYZ = of( "XYZ" );

	public static final AxisInfo XYT = of( "XYT" );

	public static final AxisInfo XYCZ = of( "XYCZ" );

	public static final AxisInfo XYCT = of( "XYCT" );

	public static final AxisInfo XYZT = of( "XYZT" );

	public static final AxisInfo XYCZT = of( "XYCZT" );

	/**
	 * Parses an axis order string such as "XYCZT" or "XYT": the inverse of
	 * {@link #toString()}. Letters may be given in any order, each of X, Y, C,
	 * Z, T may appear at most once, and letters not present map to -1. Letters
	 * are matched case-insensitively.
	 *
	 * @param axes
	 *            the axis order string.
	 * @return a new AxisInfo.
	 * @throws IllegalArgumentException
	 *             if the string is null, contains a character other than X, Y,
	 *             C, Z, T, or repeats one of them.
	 */
	public static AxisInfo of( final String axes )
	{
		if ( axes == null )
			throw new IllegalArgumentException( "The axis order string is null." );
		final int[] dims = { -1, -1, -1, -1, -1 };
		final String letters = "XYCZT";
		for ( int i = 0; i < axes.length(); i++ )
		{
			final char letter = Character.toUpperCase( axes.charAt( i ) );
			final int slot = letters.indexOf( letter );
			if ( slot < 0 )
				throw new IllegalArgumentException( "Unknown axis letter '" + axes.charAt( i ) + "' in \"" + axes + "\". Expected letters among X, Y, C, Z, T." );
			if ( dims[ slot ] >= 0 )
				throw new IllegalArgumentException( "The axis " + letter + " appears twice in \"" + axes + "\"." );
			dims[ slot ] = i;
		}
		return new AxisInfo( dims[ 0 ], dims[ 1 ], dims[ 2 ], dims[ 3 ], dims[ 4 ] );
	}

	/**
	 * Returns a new AxisInfo with the same values as this one, but with
	 * dimensionality swapped the Python order.
	 *
	 * @return a new AxisInfo.
	 */
	public AxisInfo toPython()
	{
		final int nAxes = nAxes();
		final int nx = x < 0 ? -1 : nAxes - x - 1;
		final int ny = y < 0 ? -1 : nAxes - y - 1;
		final int nz = z < 0 ? -1 : nAxes - z - 1;
		final int nc = c < 0 ? -1 : nAxes - c - 1;
		final int nt = t < 0 ? -1 : nAxes - t - 1;
		return new AxisInfo( nx, ny, nc, nz, nt );
	}

	/**
	 * Returns the number of axes this AxisInfo declares, i.e. the number of
	 * axes with an index greater than or equal to 0.
	 *
	 * @return the number of declared axes.
	 */
	public int nAxes()
	{
		int nd = 0;
		for ( final int d : new int[] { x, y, c, z, t } )
			if ( d >= 0 )
				nd++;
		return nd;
	}

	/**
	 * Returns the number of channels in the specified image, provided this
	 * AxisInfo properly represents the axes of the image. If the image does not
	 * have a channel axis, this method returns 1 (there is always at least one
	 * channel).
	 *
	 * @param img
	 *            the image.
	 * @return the number of channels in the image.
	 */
	public long nChannels( final Dimensions img )
	{
		if ( c < 0 )
			return 1l;
		return img.dimension( c );
	}

	/**
	 * Returns the number of time points in the specified image, provided this
	 * AxisInfo properly represents the axes of the image. If the image does not
	 * have a time axis, this method returns 1 (there is always at least one
	 * time point).
	 *
	 * @param img
	 *            the image.
	 * @return the number of time points in the image.
	 */
	public long nTimePoints( final Dimensions img )
	{
		if ( t < 0 )
			return 1l;
		return img.dimension( t );
	}

	/**
	 * Returns the number of pixels in the X dimension of the specified image,
	 * provided this AxisInfo properly represents the axes of the image. If the
	 * image does not have an X axis, this method returns 1.
	 *
	 * @param input
	 *            the image.
	 * @return the number of pixels in the X dimension of the image.
	 */
	public long nX( final Dimensions input )
	{
		if ( x < 0 )
			return 1l;
		return input.dimension( x );
	}

	/**
	 * Returns the number of pixels in the Y dimension of the specified image,
	 * provided this AxisInfo properly represents the axes of the image. If the
	 * image does not have a Y axis, this method returns 1.
	 *
	 * @param input
	 *            the image.
	 * @return the number of pixels in the Y dimension of the image.
	 */
	public long nY( final Dimensions input )
	{
		if ( y < 0 )
			return 1l;
		return input.dimension( y );
	}

	/**
	 * Returns the number of Z slices in the specified image, provided this
	 * AxisInfo properly represents the axes of the image. If the image does not
	 * have a Z axis, this method returns 1 (there is always at least one Z
	 * slice).
	 *
	 * @param input
	 *            the image.
	 * @return the number of Z slices in the image.
	 */
	public long nZ( final Dimensions input )
	{
		if ( z < 0 )
			return 1l;
		return input.dimension( z );
	}

	/**
	 * Returns a new AxisInfo with the same values as this one, but with the
	 * time axis removed, i.e. with the same values for X,Y,Z,C <b>possibly
	 * shifted if the time axis was before them in the order of dimensions</b>
	 * and and with T set to -1.
	 *
	 * @return a new AxisInfo with the time axis removed.
	 */
	public AxisInfo removeTimeDim()
	{
		if ( t < 0 )
			return this;

		return new AxisInfo( shift( x, t, -1 ), shift( y, t, -1 ), shift( c, t, -1 ), shift( z, t, -1 ), -1 );
	}

	/**
	 * Returns a new AxisInfo with the same values as this one, but with the Z
	 * axis removed, i.e. with the same values for X,Y,C,T <b>possibly shifted
	 * if the Z axis was before them in the order of dimensions</b> and with Z
	 * set to -1.
	 *
	 * @return a new AxisInfo with the Z axis removed.
	 */
	public AxisInfo removeZDim()
	{
		if ( z < 0 )
			return this;

		return new AxisInfo( shift( x, z, -1 ), shift( y, z, -1 ), shift( c, z, -1 ), -1, shift( t, z, -1 ) );
	}

	/**
	 * Returns a new AxisInfo with the same values as this one, but with the
	 * channel axis removed, i.e. with the same values for X,Y,Z,T <b>possibly
	 * shifted if the channel axis was before them in the order of
	 * dimensions</b> and with C set to -1.
	 *
	 * @return a new AxisInfo with the channel axis removed.
	 */
	public AxisInfo removeChannelDim()
	{
		if ( c < 0 )
			return this;

		return new AxisInfo( shift( x, c, -1 ), shift( y, c, -1 ), -1, shift( z, c, -1 ), shift( t, c, -1 ) );
	}

	/**
	 * Returns a new AxisInfo with the same values as this one, but with a
	 * channel axis inserted at the specified position, i.e. with the same
	 * values for X,Y Z,T <b>possibly shifted if the channel axis is inserted
	 * before them in the order of dimensions</b> and with C set to the
	 * specified position.
	 *
	 * @param pos
	 *            the position at which to insert the channel axis.
	 * @return a new AxisInfo.
	 * @throws IllegalStateException
	 *             if this AxisInfo already has a channel axis.
	 */
	public AxisInfo insertChannelDim( final int pos )
	{
		if ( c >= 0 )
			throw new IllegalStateException( "This AxisInfo already has a channel axis" );

		return new AxisInfo( shift( x, pos, +1 ), shift( y, pos, +1 ), pos, shift( z, pos, +1 ), shift( t, pos, +1 ) );
	}

	/**
	 * Returns a new AxisInfo in which the axes located at the dimensions
	 * {@code fromDim} and {@code toDim} have exchanged their positions,
	 * mirroring the semantics of {@code Views.permute( img, fromDim, toDim )}.
	 *
	 * @param fromDim
	 *            the first dimension to swap.
	 * @param toDim
	 *            the second dimension to swap.
	 * @return a new AxisInfo.
	 */
	public AxisInfo permute( final int fromDim, final int toDim )
	{
		final int[] dims = { x, y, c, z, t };
		for ( int i = 0; i < dims.length; i++ )
		{
			if ( dims[ i ] == fromDim )
				dims[ i ] = toDim;
			else if ( dims[ i ] == toDim )
				dims[ i ] = fromDim;
		}
		return new AxisInfo( dims[ 0 ], dims[ 1 ], dims[ 2 ], dims[ 3 ], dims[ 4 ] );
	}

	/**
	 * Shifts an axis index to account for the insertion or removal of a
	 * dimension at index {@code at}: axes at or after {@code at} are moved by
	 * {@code delta} (negative for a removal, positive for an insertion); -1
	 * indices are left alone. Callers pass -1 in the constructor slot of the
	 * removed or inserted axis itself.
	 */
	private static int shift( final int index, final int at, final int delta )
	{
		if ( index < 0 )
			return -1;
		return index >= at ? index + delta : index;
	}

	/**
	 * Returns the name of the axis at the specified dimension, or null if the
	 * dimension is not described by this AxisInfo.
	 *
	 * @param dimension
	 *            the dimension index.
	 * @return the axis name, one of "X", "Y", "C", "Z" or "T", or null.
	 */
	public String axis( final int dimension )
	{
		final int[] dims = { x, y, c, z, t };
		final String letters = "XYCZT";
		for ( int i = 0; i < dims.length; i++ )
			if ( dims[ i ] == dimension )
				return letters.substring( i, i + 1 );
		return null;
	}

	@Override
	public String toString()
	{
		// Emit the letters ordered by their dimension index, so that
		// AxisInfo.of( toString() ) is the identity.
		final int[] dims = { x, y, c, z, t };
		final String letters = "XYCZT";
		final StringBuilder sb = new StringBuilder();
		for ( int d = 0; d < nAxes(); d++ )
			for ( int i = 0; i < dims.length; i++ )
				if ( dims[ i ] == d )
				{
					sb.append( letters.charAt( i ) );
					break;
				}
		return sb.toString();
	}
}
